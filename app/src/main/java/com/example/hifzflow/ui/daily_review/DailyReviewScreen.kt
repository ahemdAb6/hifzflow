package com.example.hifzflow.ui.daily_review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

private val MushafPaper = Color(0xFFFBF6EA)
private val MushafPaperDarker = Color(0xFFF3EAD3)
private val MushafGold = Color(0xFFB68A2D)
private val MushafEmerald = Color(0xFF0D5C46)
private val MushafInk = Color(0xFF1F1D18)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReviewScreen(
    navController: NavController,
    viewModel: DailyReviewViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val current = state.reviews.getOrNull(state.currentIndex)

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafEmerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { Text("Weak-Bridge Flashcards", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MushafPaper)
                .padding(16.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = MushafEmerald, modifier = Modifier.align(Alignment.Center))
            } else if (current == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("All Caught Up!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MushafEmerald)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No weak Ayahs waiting! Practice a Surah in First Word or Blind mode and tap 'Save to Review' on any tricky Ayah.",
                        textAlign = TextAlign.Center,
                        color = MushafInk
                    )
                }
            } else {
                val firstWord = current.ayah.uthmaniText.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${current.surahName} • Ayah ${current.ayah.numberInSurah}",
                                fontWeight = FontWeight.Bold,
                                color = MushafEmerald,
                                fontSize = 15.sp
                            )
                            Surface(color = MushafPaperDarker, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Card ${state.currentIndex + 1}/${state.reviews.size}",
                                    color = MushafGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!current.previousAyahEnding.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                                color = MushafPaperDarker,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Bridge from Ayah ${current.ayah.numberInSurah - 1}:",
                                        fontSize = 11.sp,
                                        color = MushafGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "... ${current.previousAyahEnding}",
                                        fontSize = 20.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = MushafInk.copy(alpha = 0.8f),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }

                        // Flashcard Body
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 180.dp)
                                .border(1.5.dp, MushafGold, RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isAnswerShown) {
                                Text(
                                    text = current.ayah.uthmaniText,
                                    fontSize = 25.sp,
                                    lineHeight = 42.sp,
                                    fontFamily = FontFamily.Serif,
                                    color = MushafInk,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Starts with:",
                                        fontSize = 12.sp,
                                        color = MushafGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "$firstWord ...",
                                        fontSize = 28.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = MushafEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Recite Ayah ${current.ayah.numberInSurah} from memory, then tap Show Answer",
                                        fontSize = 13.sp,
                                        color = MushafInk.copy(alpha = 0.65f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!state.isAnswerShown) {
                                Button(
                                    onClick = { viewModel.showAnswer() },
                                    modifier = Modifier.weight(1.3f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MushafEmerald)
                                ) {
                                    Text("Show Answer")
                                }
                            }
                            OutlinedButton(
                                onClick = { viewModel.toggleListen() },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, MushafGold)
                            ) {
                                Text(
                                    if (state.isPlayingAudio) "Stop Audio" else "Listen",
                                    color = MushafInk
                                )
                            }
                        }

                        if (state.isAnswerShown) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.markStillHard() },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(1.dp, Color(0xFFB71C1C))
                                ) {
                                    Text("Missed Again ↻", color = Color(0xFFB71C1C))
                                }
                                Button(
                                    onClick = { viewModel.markMastered() },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MushafEmerald)
                                ) {
                                    Text("Memorized ✓")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}