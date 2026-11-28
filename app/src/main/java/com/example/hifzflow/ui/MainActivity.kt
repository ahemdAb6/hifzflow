package com.example.hifzflow.ui
import com.example.hifzflow.ui.chat.ChatScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hifzflow.common.Constants
import com.example.hifzflow.ui.daily_review.DailyReviewScreen
import com.example.hifzflow.ui.recitation.RecitationScreen
import com.example.hifzflow.ui.surah_list.SurahListScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Screen.SurahListScreen.route
                    )

                    {
                        composable(route = Screen.SurahListScreen.route) {
                            SurahListScreen(navController = navController)
                        }
                        composable(
                            route = Screen.RecitationScreen.route + "/{${Constants.PARAM_SURAH_NUMBER}}"
                        ) {
                            RecitationScreen(navController = navController)
                        }
                        composable(route = Screen.DailyReviewScreen.route) {
                            DailyReviewScreen(navController = navController)
                        }
                        composable(route = Screen.ChatScreen.route) {
                            ChatScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }
}