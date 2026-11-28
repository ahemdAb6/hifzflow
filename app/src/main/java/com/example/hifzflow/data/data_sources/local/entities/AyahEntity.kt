package com.example.hifzflow.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.hifzflow.domain.models.Ayah

@Entity(tableName = "ayahs")
data class AyahEntity(
    @PrimaryKey val id: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val uthmaniText: String,
    val normalizedText: String,
    val audioUrl: String? = null
) {
    fun toAyah(): Ayah = Ayah(
        id = id,
        surahNumber = surahNumber,
        numberInSurah = numberInSurah,
        uthmaniText = uthmaniText,
        normalizedText = normalizedText,
        audioUrl = audioUrl
    )
}