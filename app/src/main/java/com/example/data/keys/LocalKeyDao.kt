package com.example.data.keys

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

enum class RedeemAtomicOutcome {
    REDEEMED,
    ALREADY_USED,
    INVALID
}

@Dao
interface LocalKeyDao {

    @Query("SELECT * FROM local_keys WHERE code_hash = :codeHash LIMIT 1")
    suspend fun findByHash(codeHash: String): LocalKeyEntity?

    @Query(
        "UPDATE local_keys " +
            "SET is_used = 1, used_at_epoch = :usedAtEpoch " +
            "WHERE code_hash = :codeHash AND is_used = 0"
    )
    suspend fun markAsUsedIfUnused(codeHash: String, usedAtEpoch: Long): Int

    @Query("SELECT COUNT(*) FROM local_keys WHERE is_used = 1")
    fun observeUsedCount(): Flow<Int>

    @Transaction
    suspend fun redeemAtomically(codeHash: String, usedAtEpoch: Long): RedeemAtomicOutcome {
        val updatedRows = markAsUsedIfUnused(codeHash, usedAtEpoch)
        if (updatedRows > 0) {
            return RedeemAtomicOutcome.REDEEMED
        }
        val existing = findByHash(codeHash)
        return if (existing != null) {
            RedeemAtomicOutcome.ALREADY_USED
        } else {
            RedeemAtomicOutcome.INVALID
        }
    }
}
