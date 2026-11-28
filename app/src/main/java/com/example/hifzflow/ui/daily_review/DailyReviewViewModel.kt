package com.example.hifzflow.ui.daily_review

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hifzflow.common.Resource
import com.example.hifzflow.data.data_sources.local.AudioCacheSource
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.domain.use_cases.GetWeakReviewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyReviewViewModel @Inject constructor(
    private val getWeakReviewsUseCase: GetWeakReviewsUseCase,
    private val repository: QuranRepository,
    private val audioCacheSource: AudioCacheSource
) : ViewModel() {

    private val _state = mutableStateOf(DailyReviewState())
    val state: State<DailyReviewState> = _state
    private var mediaPlayer: MediaPlayer? = null

    init {
        loadReviews()
    }

    fun loadReviews() {
        getWeakReviewsUseCase().onEach { result ->
            when (result) {
                is Resource.Success -> _state.value = _state.value.copy(
                    isLoading = false,
                    reviews = (result.data ?: emptyList()).take(10),
                    currentIndex = 0,
                    isAnswerShown = false,
                    error = ""
                )
                is Resource.Error -> _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.message ?: "Error loading reviews"
                )
                is Resource.Loading -> _state.value = _state.value.copy(isLoading = true)
            }
        }.launchIn(viewModelScope)
    }

    fun showAnswer() {
        _state.value = _state.value.copy(isAnswerShown = true)
    }

    fun toggleListen() {
        val current = _state.value.reviews.getOrNull(_state.value.currentIndex) ?: return
        if (_state.value.isPlayingAudio) {
            stopAudio()
            return
        }
        val ayah = current.ayah
        val localFile = audioCacheSource.getLocalAudioFile(ayah.surahNumber, ayah.id)
        val source = if (localFile.exists()) localFile.absolutePath
        else (ayah.audioUrl ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${ayah.id}.mp3")

        _state.value = _state.value.copy(isPlayingAudio = true)
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(source)
            setOnPreparedListener { it.start() }
            setOnCompletionListener { stopAudio() }
            setOnErrorListener { _, _, _ -> stopAudio(); true }
            prepareAsync()
        }
    }

    private fun stopAudio() {
        mediaPlayer?.release()
        mediaPlayer = null
        _state.value = _state.value.copy(isPlayingAudio = false)
    }

    fun markMastered() = finishCard(memorized = true)
    fun markStillHard() = finishCard(memorized = false)

    private fun finishCard(memorized: Boolean) {
        stopAudio()
        val current = _state.value.reviews.getOrNull(_state.value.currentIndex) ?: return
        viewModelScope.launch {
            if (memorized) repository.markAyahMastered(current.ayah.id)
            else repository.postponeAyah(current.ayah.id)

            val s = _state.value   // read AFTER the suspend call
            val remaining = s.reviews.filterNot { it.ayah.id == current.ayah.id }
            _state.value = s.copy(
                reviews = remaining,
                currentIndex = if (s.currentIndex >= remaining.size) 0 else s.currentIndex,
                isAnswerShown = false,
                memorized = s.memorized + if (memorized) 1 else 0,
                hard = s.hard + if (memorized) 0 else 1
            )
        }
    }
    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}