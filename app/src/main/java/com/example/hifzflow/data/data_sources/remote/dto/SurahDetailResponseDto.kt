package com.example.hifzflow.data.data_sources.remote.dto

data class SurahDetailResponseDto(
    val code: Int,
    val status: String,
    val data: SurahDetailDataDto
)

data class SurahDetailDataDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahs: List<AyahDto>
)

data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val audio: String? = null
)