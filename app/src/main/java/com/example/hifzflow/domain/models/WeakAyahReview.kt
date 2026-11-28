package com.example.hifzflow.domain.models

data class WeakAyahReview(
    val ayah: Ayah,
    val surahName: String,
    val previousAyahEnding: String?,
    val weakWordIndices: Set<Int>,
    val totalMistakes: Int
)