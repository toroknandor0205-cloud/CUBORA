package com.cubora.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "solves",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("timestamp")]
)
data class SolveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val puzzleType: String = "333",
    val rawDurationMs: Long,
    val penalty: String = "NONE", // NONE, PLUS2, DNF
    val finalDurationMs: Long,
    val scramble: String,
    val sessionId: Long,
    val notes: String? = null
)
