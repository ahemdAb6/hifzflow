package com.example.hifzflow.data.repositories
import com.example.hifzflow.data.data_sources.remote.FirestoreSource
import com.example.hifzflow.domain.models.WeakAyahReview
import com.example.hifzflow.data.data_sources.local.dao.QuranDao
import com.example.hifzflow.data.data_sources.local.entities.AyahEntity
import com.example.hifzflow.data.data_sources.local.entities.MistakeEntity
import com.example.hifzflow.data.data_sources.remote.QuranApi
import com.example.hifzflow.domain.models.Ayah
import com.example.hifzflow.domain.models.Surah
import com.example.hifzflow.domain.use_cases.NormalizeArabicUseCase
import javax.inject.Inject

class QuranRepositoryImpl @Inject constructor(
    private val api: QuranApi,
    private val dao: QuranDao,
    private val normalizeArabic: NormalizeArabicUseCase,
    private val remote: FirestoreSource
) : QuranRepository {

    private fun Ayah.withoutBismillah(): Ayah {
        if (numberInSurah != 1 || surahNumber == 1 || surahNumber == 9) return this
        val words = uthmaniText.trim().split(Regex("\\s+"))
        if (words.size <= 4) return this
        if (!normalizeArabic(words[0]).startsWith("بسم")) return this
        return copy(uthmaniText = words.drop(4).joinToString(" "))
    }
    override suspend fun getSurahs(): List<Surah> {
        val localSurahs = dao.getAllSurahs()
        if (localSurahs.isNotEmpty()) {
            return localSurahs.map { it.toSurah() }
        }
        val remoteSurahs = api.getSurahs().data.map { it.toEntity() }
        dao.insertSurahs(remoteSurahs)
        return dao.getAllSurahs().map { it.toSurah() }
    }

    override suspend fun getSurahByNumber(surahNumber: Int): Surah? {
        return dao.getSurahByNumber(surahNumber)?.toSurah()
    }

    override suspend fun getWeakAyahReviews(): List<WeakAyahReview> {
        val allMistakes = dao.getDueMistakes(System.currentTimeMillis())
        if (allMistakes.isEmpty()) return emptyList()

        return allMistakes
            .groupBy { it.ayahId }
            .mapNotNull { (ayahId, mistakes) ->
                val ayah = dao.getAyahById(ayahId)?.toAyah()?.withoutBismillah() ?: return@mapNotNull null
                val surah = dao.getSurahByNumber(ayah.surahNumber)
                val surahName = if (surah != null) "${surah.englishName} • ${surah.arabicName}" else "Surah ${ayah.surahNumber}"

                val prevAyah = if (ayah.numberInSurah > 1) {
                    dao.getAyahBySurahAndNumber(ayah.surahNumber, ayah.numberInSurah - 1)
                } else null

                val prevEnding = prevAyah?.uthmaniText
                    ?.trim()
                    ?.split(Regex("\\s+"))
                    ?.takeLast(3)
                    ?.joinToString(" ")

                WeakAyahReview(
                    ayah = ayah,
                    surahName = surahName,
                    previousAyahEnding = prevEnding,
                    weakWordIndices = mistakes.map { it.wordIndex }.toSet(),
                    totalMistakes = mistakes.sumOf { it.mistakeCount }
                )
            }
    }

    override suspend fun markAyahMastered(ayahId: Int) {
        dao.clearMistakesForAyah(ayahId)
        remote.deleteMistakes(ayahId)
    }

    override suspend fun postponeAyah(ayahId: Int) {
        val tomorrow = System.currentTimeMillis() + 24L * 60 * 60 * 1000
        dao.postponeAyah(ayahId, tomorrow)
    }

    override suspend fun getWeakAyahCount(): Int {
        return dao.getDueAyahCount(System.currentTimeMillis())
    }

    override suspend fun getSurahAyahs(surahNumber: Int): List<Ayah> {
        val localAyahs = dao.getAyahsBySurah(surahNumber)
        if (localAyahs.isNotEmpty()) {
            return localAyahs.map { it.toAyah().withoutBismillah() }
        }
        val remoteData = api.getSurahUthmani(surahNumber).data
        val entities = remoteData.ayahs.map { dto ->
            AyahEntity(
                id = dto.number,
                surahNumber = surahNumber,
                numberInSurah = dto.numberInSurah,
                uthmaniText = dto.text,
                normalizedText = normalizeArabic(dto.text),
                audioUrl = dto.audio
            )
        }
        dao.insertAyahs(entities)
        return dao.getAyahsBySurah(surahNumber).map { it.toAyah().withoutBismillah() }
    }

    override suspend fun updateFadeLevel(surahNumber: Int, level: Int) {
        dao.updateFadeLevel(surahNumber, level)
        remote.saveFadeLevel(surahNumber, level)
    }

    override suspend fun recordWordMistake(ayahId: Int, surahNumber: Int, wordIndex: Int) {
        val existing = dao.getMistake(ayahId, wordIndex)
        val now = System.currentTimeMillis()
        val updated = if (existing != null) {
            existing.copy(
                mistakeCount = existing.mistakeCount + 1,
                lastMistakeAt = now,
                nextReviewAt = now,
                isSynced = false
            )
        } else {
            MistakeEntity(
                ayahId = ayahId,
                surahNumber = surahNumber,
                wordIndex = wordIndex,
                lastMistakeAt = now,
                nextReviewAt = now,
                isSynced = false
            )
        }
        dao.upsertMistake(updated)
        remote.saveMistake(updated)
    }
}