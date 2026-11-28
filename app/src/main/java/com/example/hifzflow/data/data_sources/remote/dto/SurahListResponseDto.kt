package com.example.hifzflow.data.data_sources.remote.dto

import com.example.hifzflow.data.data_sources.local.entities.SurahEntity

data class SurahListResponseDto(
    val code: Int,
    val status: String,
    val data: List<SurahDto>
)

data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String
) {
    fun toEntity(): SurahEntity = SurahEntity(
        number = number,
        arabicName = name,
        englishName = englishName,
        numberOfAyahs = numberOfAyahs,
        revelationType = revelationType
    )
}