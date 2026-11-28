package com.example.hifzflow.data.data_sources.local.entities

import androidx.room.Entity

@Entity(
    tableName = "word_mistakes",
    primaryKeys = ["ayahId", "wordIndex"]
)
data class MistakeEntity(
    val ayahId: Int,
    val surahNumber: Int,
    val wordIndex: Int,
    val mistakeCount: Int = 1,
    val lastMistakeAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)