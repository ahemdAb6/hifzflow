package com.example.hifzflow.domain.models

data class Surah(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val unlockedFadeLevel: Int = 1
)