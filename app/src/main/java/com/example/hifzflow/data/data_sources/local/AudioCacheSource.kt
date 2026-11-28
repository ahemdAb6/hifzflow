package com.example.hifzflow.data.data_sources.local

import android.content.Context
import com.example.hifzflow.domain.models.Ayah
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioCacheSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getLocalAudioFile(surahNumber: Int, ayahId: Int): File {
        val dir = File(context.filesDir, "quran_audio/$surahNumber")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$ayahId.mp3")
    }

    fun isSurahDownloaded(surahNumber: Int, ayahs: List<Ayah>): Boolean {
        if (ayahs.isEmpty()) return false
        return ayahs.all { getLocalAudioFile(surahNumber, it.id).exists() }
    }

    suspend fun downloadSurahAudio(
        surahNumber: Int,
        ayahs: List<Ayah>,
        onProgress: (Int, Int) -> Unit
    ) = withContext(Dispatchers.IO) {
        ayahs.forEachIndexed { index, ayah ->
            val target = getLocalAudioFile(surahNumber, ayah.id)
            if (!target.exists()) {
                val url = ayah.audioUrl ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${ayah.id}.mp3"
                val temp = File(target.parentFile, "${ayah.id}.tmp")
                URL(url).openStream().use { input ->
                    temp.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                temp.renameTo(target)
            }
            withContext(Dispatchers.Main) {
                onProgress(index + 1, ayahs.size)
            }
        }
    }
}