package com.example.core.sync

import com.example.core.model.LocalizedText

enum class SyncState {
    LOCAL_ONLY_STAGE_1,
    QUEUED_FOR_ONLINE_SYNC,
    SYNCED
}

data class SyncStatusSummary(
    val pendingOperationsCount: Int,
    val lastSyncTimestampMillis: Long?,
    val state: SyncState,
    val description: LocalizedText
)

/**
 * Abstraction for future online synchronization when internet access returns.
 * Stage 1 persists progress locally in Room and queues records for Stage 2+ sync.
 */
interface SyncManager {
    suspend fun getSyncSummary(): SyncStatusSummary
    suspend fun markAllLocalRecordsQueuedForFutureSync()
}
