package com.example.hifzflow.ui.surah_list

import com.example.hifzflow.domain.models.Surah
import com.example.hifzflow.domain.models.ReadingBookmark
data class SurahListState(
    val isLoading: Boolean = false,
    val surahs: List<Surah> = emptyList(),
    val searchQuery: String = "",
    val bookmark: ReadingBookmark? = null,
    val revelationFilter: String = "All",
    val weakAyahCount: Int = 0,
    val statusText: String = "Initializing...",
    val error: String = ""
) {
    val filteredSurahs: List<Surah>
        get() = surahs
            .filter {
                revelationFilter == "All" ||
                        it.revelationType.equals(revelationFilter, ignoreCase = true)
            }
            .filter {
                searchQuery.isBlank() ||
                        it.englishName.contains(searchQuery, ignoreCase = true) ||
                        it.arabicName.contains(searchQuery) ||
                        it.number.toString() == searchQuery.trim()
            }
}