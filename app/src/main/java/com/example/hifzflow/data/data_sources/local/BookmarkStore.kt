package com.example.hifzflow.data.data_sources.local

import android.content.Context
import com.example.hifzflow.data.data_sources.remote.FirestoreSource
import com.example.hifzflow.domain.models.ReadingBookmark
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkStore @Inject constructor(
    @ApplicationContext context: Context,
    private val remote: FirestoreSource
) {
    private val prefs = context.getSharedPreferences("hifz_bookmark", Context.MODE_PRIVATE)

    fun get(): ReadingBookmark? {
        val ayahId = prefs.getInt("ayahId", -1)
        if (ayahId == -1) return null
        return ReadingBookmark(
            surahNumber = prefs.getInt("surahNumber", 1),
            ayahId = ayahId,
            ayahNumber = prefs.getInt("ayahNumber", 1),
            surahName = prefs.getString("surahName", "") ?: ""
        )
    }

    fun save(b: ReadingBookmark) {
        prefs.edit()
            .putInt("surahNumber", b.surahNumber)
            .putInt("ayahId", b.ayahId)
            .putInt("ayahNumber", b.ayahNumber)
            .putString("surahName", b.surahName)
            .apply()
        remote.saveBookmark(b)
    }

    fun clear() {
        prefs.edit().clear().apply()
        remote.clearBookmark()
    }
}