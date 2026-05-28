package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val colorIndex: Int = 0, // 0 = default, 1..7 = themed colors
    val isPinned: Boolean = false,
    val inRecycleBin: Boolean = false,
    val deletedAt: Long? = null
)
