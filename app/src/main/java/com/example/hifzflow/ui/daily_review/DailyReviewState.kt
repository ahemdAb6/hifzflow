package com.example.hifzflow.ui.daily_review

import com.example.hifzflow.domain.models.WeakAyahReview

data class DailyReviewState(
    val memorized: Int = 0,
    val hard: Int = 0,
    val isLoading: Boolean = false,
    val reviews: List<WeakAyahReview> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerShown: Boolean = false,
    val isPlayingAudio: Boolean = false,
    val error: String = ""
)