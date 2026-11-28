package com.example.hifzflow.ui.surah_list
import com.example.hifzflow.data.data_sources.local.BookmarkStore
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hifzflow.data.data_sources.local.dao.QuranDao
import com.example.hifzflow.data.repositories.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class SurahListViewModel @Inject constructor(
    private val repository: QuranRepository,
    private val dao: QuranDao,
    private val bookmarkStore: BookmarkStore
) : ViewModel() {

    fun refreshBookmark() {
        _state.value = _state.value.copy(bookmark = bookmarkStore.get())
    }
    private val _state = mutableStateOf(SurahListState())
    val state: State<SurahListState> = _state

    init {
        getSurahs()
        refreshWeakCount()
    }

    fun onSearchQueryChange(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }
    fun onFilterChange(filter: String) {
        _state.value = _state.value.copy(revelationFilter = filter)
    }

    fun refreshWeakCount() {
        viewModelScope.launch {
            val count = repository.getWeakAyahCount()
            _state.value = _state.value.copy(weakAyahCount = count)
        }
    }

    fun getSurahs() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = "", statusText = "1. Checking Room...")
            try {
                val dbJob = CoroutineScope(Dispatchers.IO).async {
                    dao.getAllSurahs().map { it.toSurah() }
                }
                val cached = withTimeoutOrNull(2_000L) { dbJob.await() }

                if (cached == null) {
                    _state.value = _state.value.copy(isLoading = false, error = "Room DB timed out!")
                    return@launch
                }
                if (cached.isNotEmpty()) {
                    _state.value = _state.value.copy(isLoading = false, surahs = cached, error = "")
                    return@launch
                }

                _state.value = _state.value.copy(statusText = "2. Calling Quran API...")
                val apiJob = CoroutineScope(Dispatchers.IO).async {
                    repository.getSurahs()
                }
                val result = withTimeoutOrNull(6_000L) { apiJob.await() }
                if (result != null) {
                    _state.value = _state.value.copy(isLoading = false, surahs = result, error = "")
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "API timeout. Check emulator Wi-Fi and tap Retry."
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Error: ${e.localizedMessage}"
                )
            }
        }
    }
}