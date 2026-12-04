package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import com.example.core.assessment.AudioStreamChunk
import com.example.core.assessment.Stage2StreamingAssessmentEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean

class AudioPracticeManager(private val context: Context) {

    private val captureScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentOutputFile: File? = null

    private val isRecordingFlag = AtomicBoolean(false)
    private val isPausedFlag = AtomicBoolean(false)

    @Volatile
    private var latestRmsNormalized: Float = 0f

    @Volatile
    private var ambientNoiseFloor: Float = 0.03f

    @Volatile
    private var totalPcmBytesWritten: Long = 0L

    @SuppressLint("MissingPermission")
    fun startStreamingRecording(
        surahNumber: Int,
        ayahNumber: Int,
        onChunkReady: suspend (AudioStreamChunk) -> Unit,
        onRecordingError: (String) -> Unit
    ): Result<String> {
        return runCatching {
            stopPlayback()
            stopAudioRecordInternal()

            val recordingsDir = File(context.filesDir, "recitation_practice").apply {
                if (!exists()) mkdirs()
            }
            val fileName = "practice_s${surahNumber}_a${ayahNumber}_${System.currentTimeMillis()}.wav"
            val outputFile = File(recordingsDir, fileName)
            currentOutputFile = outputFile

            val sampleRate = SAMPLE_RATE_HZ
            val minBuffer = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate)

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer * 2
            )

            check(recorder.state == AudioRecord.STATE_INITIALIZED) {
                "Unable to initialize AudioRecord microphone capture"
            }

            audioRecord = recorder
            isRecordingFlag.set(true)
            isPausedFlag.set(false)
            totalPcmBytesWritten = 0L
            ambientNoiseFloor = 0.03f
            latestRmsNormalized = 0f

            val sessionStartMillis = System.currentTimeMillis()
            recorder.startRecording()

            recordingJob = captureScope.launch {
                RandomAccessFile(outputFile, "rw").use { wavFile ->
                    // Reserve 44-byte RIFF/WAV header
                    wavFile.write(ByteArray(44))

                    val readBuffer = ShortArray(FRAME_SIZE_SAMPLES)
                    val chunkSamples = mutableListOf<Short>()
                    val byteBuffer = ByteBuffer.allocate(FRAME_SIZE_SAMPLES * 2)
                        .order(ByteOrder.LITTLE_ENDIAN)

                    while (isActive && isRecordingFlag.get()) {
                        val readCount = recorder.read(readBuffer, 0, readBuffer.size)
                        if (readCount <= 0) continue

                        if (isPausedFlag.get()) {
                            latestRmsNormalized = 0f
                            continue
                        }

                        val frameRms = Stage2StreamingAssessmentEngine.computeRmsNormalized(
                            readBuffer,
                            readCount
                        )
                        latestRmsNormalized = frameRms

                        // Slowly adapt ambient noise floor on quiet frames
                        if (frameRms < ambientNoiseFloor * 1.4f) {
                            ambientNoiseFloor = (ambientNoiseFloor * 0.92f) + (frameRms * 0.08f)
                        }

                        byteBuffer.clear()
                        for (i in 0 until readCount) {
                            val sample = readBuffer[i]
                            byteBuffer.putShort(sample)
                            chunkSamples.add(sample)
                        }
                        wavFile.write(byteBuffer.array(), 0, readCount * 2)
                        totalPcmBytesWritten += readCount * 2L

                        // Emit ~1.2 second streaming chunks while recording continues
                        if (chunkSamples.size >= STREAM_CHUNK_SAMPLES) {
                            val chunkArray = chunkSamples.toShortArray()
                            chunkSamples.clear()
                            val chunkRms = Stage2StreamingAssessmentEngine.computeRmsNormalized(chunkArray)
                            onChunkReady(
                                AudioStreamChunk(
                                    pcmSamples = chunkArray,
                                    sampleRateHz = sampleRate,
                                    timestampMillis = System.currentTimeMillis() - sessionStartMillis,
                                    rmsNormalized = chunkRms,
                                    ambientNoiseFloor = ambientNoiseFloor
                                )
                            )
                        }
                    }

                    // Finalize WAV header with real PCM data size
                    writeWavHeader(wavFile, totalPcmBytesWritten, sampleRate)
                }
            }

            outputFile.absolutePath
        }.onFailure { err ->
            isRecordingFlag.set(false)
            onRecordingError(err.localizedMessage ?: "Unable to start live recording")
        }
    }

    fun setRecordingPaused(paused: Boolean) {
        isPausedFlag.set(paused)
    }

    fun getMaxAmplitudeNormalized(): Float = latestRmsNormalized

    fun getAmbientNoiseFloor(): Float = ambientNoiseFloor

    suspend fun stopRecording(): Result<String> {
        return runCatching {
            val path = currentOutputFile?.absolutePath
                ?: throw IllegalStateException("No active recording file")
            isRecordingFlag.set(false)
            isPausedFlag.set(false)
            try {
                audioRecord?.stop()
            } catch (_: IllegalStateException) {
            }
            recordingJob?.join()
            recordingJob = null
            releaseRecorder()
            latestRmsNormalized = 0f
            path
        }
    }

    fun playLocalRecording(filePath: String, onCompletion: () -> Unit): Result<Unit> {
        return runCatching {
            stopPlayback()
            val file = File(filePath)
            require(file.exists() && file.length() > 44) {
                "Recording file is empty or unavailable"
            }
            val player = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    onCompletion()
                }
                start()
            }
            mediaPlayer = player
        }
    }

    fun stopPlayback() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: IllegalStateException) {
            }
            player.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopAudioRecordInternal()
        stopPlayback()
    }

    private fun stopAudioRecordInternal() {
        isRecordingFlag.set(false)
        isPausedFlag.set(false)
        recordingJob?.cancel()
        recordingJob = null
        releaseRecorder()
    }

    private fun releaseRecorder() {
        audioRecord?.let { recorder ->
            try {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    recorder.stop()
                }
                recorder.release()
            } catch (_: Exception) {
            }
        }
        audioRecord = null
    }

    private fun writeWavHeader(wavFile: RandomAccessFile, pcmDataBytes: Long, sampleRate: Int) {
        val totalDataLen = pcmDataBytes + 36
        val byteRate = sampleRate * 2L
        val header = ByteArrayOutputStream(44).apply {
            write("RIFF".toByteArray())
            write(intToLittleEndian(totalDataLen.toInt()))
            write("WAVE".toByteArray())
            write("fmt ".toByteArray())
            write(intToLittleEndian(16)) // PCM subchunk size
            write(shortToLittleEndian(1)) // PCM format
            write(shortToLittleEndian(1)) // Mono
            write(intToLittleEndian(sampleRate))
            write(intToLittleEndian(byteRate.toInt()))
            write(shortToLittleEndian(2)) // Block align
            write(shortToLittleEndian(16)) // Bits per sample
            write("data".toByteArray())
            write(intToLittleEndian(pcmDataBytes.toInt()))
        }.toByteArray()

        wavFile.seek(0)
        wavFile.write(header)
    }

    private fun intToLittleEndian(value: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    private fun shortToLittleEndian(value: Short): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value).array()

    companion object {
        const val SAMPLE_RATE_HZ = 16_000
        private const val FRAME_SIZE_SAMPLES = 1600 // 100ms per frame
        private const val STREAM_CHUNK_SAMPLES = 19_200 // 1.2s segments
    }
}
