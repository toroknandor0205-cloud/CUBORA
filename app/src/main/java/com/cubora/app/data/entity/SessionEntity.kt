package com.cubora.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val puzzleType: String = "333",
    val createdAt: Long = System.currentTimeMillis(),
    val isCurrent: Boolean = false
)
