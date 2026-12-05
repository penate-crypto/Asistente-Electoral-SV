package com.example.data.keys

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity matching the pre-populated SQLite schema of assets/keys.db:
 *   CREATE TABLE local_keys (
 *       id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
 *       code_hash TEXT NOT NULL,
 *       is_used INTEGER NOT NULL DEFAULT 0,
 *       used_at_epoch INTEGER
 *   )
 *   CREATE UNIQUE INDEX index_local_keys_code_hash ON local_keys (code_hash)
 */
@Entity(
    tableName = "local_keys",
    indices = [
        Index(
            value = ["code_hash"],
            name = "index_local_keys_code_hash",
            unique = true
        )
    ]
)
data class LocalKeyEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "code_hash")
    val codeHash: String,

    @ColumnInfo(name = "is_used", defaultValue = "0")
    val isUsed: Int = 0,

    @ColumnInfo(name = "used_at_epoch")
    val usedAtEpoch: Long? = null
)
