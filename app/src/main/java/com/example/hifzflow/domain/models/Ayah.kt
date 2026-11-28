package com.example.hifzflow.domain.models

data class Ayah(
    val id: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val uthmaniText: String,
    val normalizedText: String,
    val audioUrl: String? = null
)