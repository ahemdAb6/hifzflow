package com.example.hifzflow.data.repositories

import com.example.hifzflow.domain.models.Ayah
import com.example.hifzflow.domain.models.Surah
import com.example.hifzflow.domain.models.WeakAyahReview
interface QuranRepository {

    suspend fun postponeAyah(ayahId: Int)
    suspend fun getWeakAyahReviews(): List<WeakAyahReview>
    suspend fun markAyahMastered(ayahId: Int)
    suspend fun getWeakAyahCount(): Int
    suspend fun getSurahs(): List<Surah>
    suspend fun getSurahAyahs(surahNumber: Int): List<Ayah>
    suspend fun updateFadeLevel(surahNumber: Int, level: Int)
    suspend fun recordWordMistake(ayahId: Int, surahNumber: Int, wordIndex: Int)

    suspend fun getSurahByNumber(surahNumber: Int): Surah?
}