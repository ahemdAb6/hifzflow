package com.example.hifzflow.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hifzflow.data.data_sources.local.entities.AyahEntity
import com.example.hifzflow.data.data_sources.local.entities.MistakeEntity
import com.example.hifzflow.data.data_sources.local.entities.SurahEntity

@Dao
interface QuranDao {

    @Query("SELECT * FROM surahs ORDER BY number ASC")
    suspend fun getAllSurahs(): List<SurahEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("UPDATE surahs SET unlockedFadeLevel = :level WHERE number = :surahNumber")
    suspend fun updateFadeLevel(surahNumber: Int, level: Int)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAyahsBySurah(surahNumber: Int): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Query("SELECT * FROM word_mistakes WHERE ayahId = :ayahId AND wordIndex = :wordIndex LIMIT 1")
    suspend fun getMistake(ayahId: Int, wordIndex: Int): MistakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: MistakeEntity)

    @Query("SELECT * FROM word_mistakes WHERE surahNumber = :surahNumber")
    suspend fun getMistakesBySurah(surahNumber: Int): List<MistakeEntity>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurahByNumber(surahNumber: Int): SurahEntity?

    @Query("SELECT * FROM word_mistakes ORDER BY mistakeCount DESC, lastMistakeAt DESC")
    suspend fun getAllMistakes(): List<MistakeEntity>

    @Query("SELECT * FROM ayahs WHERE id = :ayahId LIMIT 1")
    suspend fun getAyahById(ayahId: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND numberInSurah = :numberInSurah LIMIT 1")
    suspend fun getAyahBySurahAndNumber(surahNumber: Int, numberInSurah: Int): AyahEntity?

    @Query("DELETE FROM word_mistakes WHERE ayahId = :ayahId")
    suspend fun clearMistakesForAyah(ayahId: Int)

    @Query("SELECT COUNT(DISTINCT ayahId) FROM word_mistakes")
    suspend fun getWeakAyahCount(): Int

    @Query("SELECT * FROM word_mistakes WHERE nextReviewAt <= :now ORDER BY mistakeCount DESC, lastMistakeAt DESC")
    suspend fun getDueMistakes(now: Long): List<MistakeEntity>

    @Query("SELECT COUNT(DISTINCT ayahId) FROM word_mistakes WHERE nextReviewAt <= :now")
    suspend fun getDueAyahCount(now: Long): Int

    @Query("UPDATE word_mistakes SET nextReviewAt = :next WHERE ayahId = :ayahId")
    suspend fun postponeAyah(ayahId: Int, next: Long)
}