package com.example.hifzflow.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.hifzflow.domain.models.Surah

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val unlockedFadeLevel: Int = 1
) {
    fun toSurah(): Surah = Surah(
        number = number,
        arabicName = arabicName,
        englishName = englishName,
        numberOfAyahs = numberOfAyahs,
        revelationType = revelationType,
        unlockedFadeLevel = unlockedFadeLevel
    )
}