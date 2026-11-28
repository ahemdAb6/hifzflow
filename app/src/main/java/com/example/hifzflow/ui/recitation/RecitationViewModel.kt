package com.example.hifzflow.ui.recitation
import com.example.hifzflow.data.data_sources.local.BookmarkStore
import com.example.hifzflow.domain.models.Ayah
import com.example.hifzflow.domain.models.ReadingBookmark
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hifzflow.common.Constants
import com.example.hifzflow.common.Resource
import com.example.hifzflow.data.data_sources.local.AudioCacheSource
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.domain.use_cases.GetSurahDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecitationViewModel @Inject constructor(
    private val bookmarkStore: BookmarkStore,
    private val getSurahDetailUseCase: GetSurahDetailUseCase,
    private val repository: QuranRepository,
    private val audioCacheSource: AudioCacheSource,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(RecitationState())
    val state: State<RecitationState> = _state

    private var mediaPlayer: MediaPlayer? = null
    private var echoJob: Job? = null

    init {
        val surahNumber = savedStateHandle.get<String>(Constants.PARAM_SURAH_NUMBER)?.toIntOrNull() ?: 1
        _state.value = _state.value.copy(surahNumber = surahNumber, surahTitle = "Surah $surahNumber")
        loadSurahTitle(surahNumber)
        loadSurah(surahNumber)
    }

    private fun loadSurahTitle(surahNumber: Int) {
        viewModelScope.launch {
            val surah = repository.getSurahByNumber(surahNumber)
            if (surah != null) {
                _state.value = _state.value.copy(
                    surahTitle = "${surah.englishName} • ${surah.arabicName}"
                )
            }
        }
    }

    fun loadSurah(surahNumber: Int) {
        getSurahDetailUseCase(surahNumber).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    val ayahs = result.data ?: emptyList()
                    val bm = bookmarkStore.get()?.takeIf { it.surahNumber == surahNumber }
                    val startIndex = bm
                        ?.let { b -> ayahs.indexOfFirst { it.id == b.ayahId } }
                        ?.takeIf { it >= 0 } ?: 0
                    _state.value = _state.value.copy(
                        isLoading = false,
                        ayahs = ayahs,
                        activeAyahIndex = startIndex,
                        bookmarkedAyahId = bm?.ayahId,
                        isAudioOfflineReady = audioCacheSource.isSurahDownloaded(surahNumber, ayahs),
                        error = ""
                    )
                }
                is Resource.Error -> _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.message ?: "Unexpected error"
                )
                is Resource.Loading -> _state.value = _state.value.copy(isLoading = true, error = "")
            }
        }.launchIn(viewModelScope)
    }
    fun toggleBookmark(ayah: Ayah) {
        val s = _state.value
        if (s.bookmarkedAyahId == ayah.id) {
            bookmarkStore.clear()
            _state.value = s.copy(bookmarkedAyahId = null)
        } else {
            bookmarkStore.save(
                ReadingBookmark(
                    surahNumber = s.surahNumber,
                    ayahId = ayah.id,
                    ayahNumber = ayah.numberInSurah,
                    surahName = s.surahTitle.substringBefore("•").trim()
                )
            )
            _state.value = s.copy(bookmarkedAyahId = ayah.id)
        }
    }
    fun downloadSurahForOffline() {
        val s = _state.value
        if (s.isDownloadingAudio || s.ayahs.isEmpty()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isDownloadingAudio = true,
                downloadProgress = "0/${s.ayahs.size}",
                audioStatus = "Saving audio for offline use..."
            )
            try {
                audioCacheSource.downloadSurahAudio(s.surahNumber, s.ayahs) { done, total ->
                    _state.value = _state.value.copy(downloadProgress = "$done/$total")
                }
                _state.value = _state.value.copy(
                    isDownloadingAudio = false,
                    isAudioOfflineReady = true,
                    downloadProgress = "",
                    audioStatus = "Saved offline! Works without internet."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isDownloadingAudio = false,
                    downloadProgress = "",
                    audioStatus = "Download failed: check internet"
                )
            }
        }
    }

    fun setFadeLevel(level: Int) {
        _state.value = _state.value.copy(
            fadeLevel = level,
            revealedAyahIds = emptySet(),
            masteredAyahIds = emptySet(),
            weakAyahIds = emptySet(),
            activeAyahIndex = 0
        )
        viewModelScope.launch { repository.updateFadeLevel(_state.value.surahNumber, level) }
    }

    fun onAyahClick(index: Int, ayahId: Int) {
        val s = _state.value
        val updatedRevealed = if (s.fadeLevel > 1) s.revealedAyahIds + ayahId else s.revealedAyahIds
        _state.value = s.copy(
            activeAyahIndex = index,
            revealedAyahIds = updatedRevealed
        )
        if (s.isPlayingAudio) {
            playCurrentAyah()
        }
    }

    fun revealNextAyah() {
        val s = _state.value
        val ayah = s.ayahs.getOrNull(s.activeAyahIndex) ?: return
        _state.value = s.copy(revealedAyahIds = s.revealedAyahIds + ayah.id)
    }

    fun markAyahResult(ayahId: Int, index: Int, gotIt: Boolean) {
        val s = _state.value
        val nextIndex = if (index < s.ayahs.lastIndex) index + 1 else index
        _state.value = s.copy(
            activeAyahIndex = nextIndex,
            revealedAyahIds = s.revealedAyahIds + ayahId,
            masteredAyahIds = if (gotIt) s.masteredAyahIds + ayahId else s.masteredAyahIds - ayahId,
            weakAyahIds = if (!gotIt) s.weakAyahIds + ayahId else s.weakAyahIds - ayahId
        )
        if (!gotIt) {
            viewModelScope.launch {
                repository.recordWordMistake(ayahId, s.surahNumber, 0)
            }
        }
    }

    fun resetProgress() {
        stopAudio()
        _state.value = _state.value.copy(
            activeAyahIndex = 0,
            revealedAyahIds = emptySet(),
            masteredAyahIds = emptySet(),
            weakAyahIds = emptySet()
        )
    }

    fun togglePlay(echoMode: Boolean) {
        val s = _state.value
        if (s.isPlayingAudio && s.isEchoMode == echoMode) {
            stopAudio()
        } else {
            echoJob?.cancel()
            _state.value = s.copy(isPlayingAudio = true, isEchoMode = echoMode)
            playCurrentAyah()
        }
    }

    fun stopAudio() {
        echoJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
        _state.value = _state.value.copy(isPlayingAudio = false, isEchoMode = false, audioStatus = "")
    }

    private fun playCurrentAyah() {
        val s = _state.value
        val ayah = s.ayahs.getOrNull(s.activeAyahIndex) ?: run { stopAudio(); return }

        echoJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null

        val localFile = audioCacheSource.getLocalAudioFile(s.surahNumber, ayah.id)
        val source = if (localFile.exists()) localFile.absolutePath
        else (ayah.audioUrl ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${ayah.id}.mp3")

        val offlineTag = if (localFile.exists()) " (Offline)" else ""
        _state.value = _state.value.copy(
            audioStatus = if (s.isEchoMode) "Listen Ayah ${ayah.numberInSurah}$offlineTag..."
            else "Playing Ayah ${ayah.numberInSurah}$offlineTag..."
        )

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { onAyahAudioFinished() }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isPlayingAudio = false,
                        audioStatus = "Audio error: check internet or tap Save Audio"
                    )
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _state.value = _state.value.copy(isPlayingAudio = false, audioStatus = "Audio failed")
        }
    }

    private fun onAyahAudioFinished() {
        val s = _state.value
        if (!s.isPlayingAudio) return

        echoJob = viewModelScope.launch {
            if (s.isEchoMode) {
                _state.value = _state.value.copy(audioStatus = "Your turn! Recite Ayah ${s.activeAyahIndex + 1} from memory...")
                delay(4000L)
            }
            val latest = _state.value
            if (latest.isPlayingAudio && latest.activeAyahIndex < latest.ayahs.lastIndex) {
                _state.value = latest.copy(activeAyahIndex = latest.activeAyahIndex + 1)
                playCurrentAyah()
            } else {
                stopAudio()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}