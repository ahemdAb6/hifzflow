package com.example.hifzflow.ui.recitation

import com.example.hifzflow.domain.models.Ayah

data class RecitationState(
    val bookmarkedAyahId: Int? = null,
    val isLoading: Boolean = false,
    val surahNumber: Int = 1,
    val surahTitle: String = "Surah 1",
    val ayahs: List<Ayah> = emptyList(),
    val fadeLevel: Int = 1, // 1 = Read, 2 = First Word, 3 = Blind
    val activeAyahIndex: Int = 0,
    val revealedAyahIds: Set<Int> = emptySet(),
    val masteredAyahIds: Set<Int> = emptySet(),
    val weakAyahIds: Set<Int> = emptySet(),
    val isPlayingAudio: Boolean = false,
    val isEchoMode: Boolean = false,
    val audioStatus: String = "",
    val isAudioOfflineReady: Boolean = false,
    val isDownloadingAudio: Boolean = false,
    val downloadProgress: String = "",
    val error: String = ""
)