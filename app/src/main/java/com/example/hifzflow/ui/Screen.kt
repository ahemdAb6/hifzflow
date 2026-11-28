package com.example.hifzflow.ui

sealed class Screen(val route: String) {
    object ChatScreen : Screen("chat_screen")
    object SurahListScreen : Screen("surah_list_screen")
    object RecitationScreen : Screen("recitation_screen")
    object DailyReviewScreen : Screen("daily_review_screen")
}