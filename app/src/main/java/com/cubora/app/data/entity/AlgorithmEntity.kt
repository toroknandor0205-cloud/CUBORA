package com.cubora.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "algorithms")
data class AlgorithmEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val caseId: String,
    val moves: String,
    val difficulty: Int = 1,
    val recognition: String = "",
    val description: String = ""
)
