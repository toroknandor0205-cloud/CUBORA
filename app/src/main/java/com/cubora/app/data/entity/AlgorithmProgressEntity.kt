package com.cubora.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "algorithm_progress",
    foreignKeys = [
        ForeignKey(
            entity = AlgorithmEntity::class,
            parentColumns = ["id"],
            childColumns = ["algorithmId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AlgorithmProgressEntity(
    @PrimaryKey val algorithmId: String,
    val status: String = "NOT_STARTED", // NOT_STARTED, LEARNING, PRACTICING, FAMILIAR, MASTERED
    val lastPracticed: Long? = null,
    val successCount: Int = 0,
    val failCount: Int = 0,
    val reviewIntervalDays: Int = 1
)
