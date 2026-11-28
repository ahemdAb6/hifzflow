package com.example.hifzflow.ui.recitation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.hifzflow.domain.models.Ayah

private val MushafPaper = Color(0xFFFBF6EA)
private val MushafPaperDarker = Color(0xFFF3EAD3)
private val MushafGold = Color(0xFFB68A2D)
private val MushafEmerald = Color(0xFF0D5C46)
private val MushafInk = Color(0xFF1F1D18)
private val MistakeTint = Color(0xFFFCE4E4)
private val MistakeInk = Color(0xFFB71C1C)
private val SuccessTint = Color(0xFFE8F5E9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecitationScreen(
    navController: NavController,
    viewModel: RecitationViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val levelLabels = listOf("Read", "First Word", "Blind")
    val listState = rememberLazyListState()
    val hasBismillah = state.surahNumber != 1 && state.surahNumber != 9 && state.ayahs.isNotEmpty()
    val arabicTitle = state.surahTitle.substringAfter("•", state.surahTitle).trim()

    LaunchedEffect(state.activeAyahIndex, state.ayahs.size, state.fadeLevel) {
        if (state.ayahs.isNotEmpty()) {
            val base = 1 + if (hasBismillah) 1 else 0   // banner + optional Bismillah
            listState.animateScrollToItem((base + state.activeAyahIndex).coerceAtLeast(0))
        }
    }

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafEmerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = state.surahTitle,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.downloadSurahForOffline() },
                        enabled = !state.isDownloadingAudio && !state.isAudioOfflineReady
                    ) {
                        Text(
                            text = when {
                                state.isAudioOfflineReady -> "Offline ✓"
                                state.isDownloadingAudio -> state.downloadProgress
                                else -> "Save Audio"
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MushafPaperDarker,
                border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    if (state.audioStatus.isNotBlank()) {
                        Text(
                            text = state.audioStatus,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MushafEmerald,
                            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.togglePlay(echoMode = false) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isPlayingAudio && !state.isEchoMode) MistakeInk else MushafEmerald
                            )
                        ) {
                            Text(if (state.isPlayingAudio && !state.isEchoMode) "Stop" else "Play", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.togglePlay(echoMode = true) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isPlayingAudio && state.isEchoMode) MistakeInk else MushafGold
                            )
                        ) {
                            Text(if (state.isPlayingAudio && state.isEchoMode) "Stop" else "Echo", fontSize = 12.sp)
                        }

                        if (state.fadeLevel > 1) {
                            OutlinedButton(
                                onClick = { viewModel.revealNextAyah() },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                border = BorderStroke(1.dp, MushafEmerald)
                            ) {
                                Text("Check", fontSize = 12.sp, color = MushafEmerald)
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetProgress() },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.6f))
                        ) {
                            Text("Reset", fontSize = 12.sp, color = MushafInk)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MushafPaper)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MushafPaperDarker)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                levelLabels.forEachIndexed { index, label ->
                    val level = index + 1
                    val selected = state.fadeLevel == level
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.setFadeLevel(level) },
                        color = if (selected) MushafEmerald else MushafPaper,
                        border = BorderStroke(1.dp, if (selected) MushafEmerald else MushafGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MushafInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            // Book page: double gold frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(10.dp)
                    .border(2.dp, MushafGold, RoundedCornerShape(12.dp))
                    .padding(4.dp)
                    .border(0.8.dp, MushafGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .background(MushafPaper, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (state.fadeLevel == 1) 0.dp else 8.dp)
                ) {
                    if (state.ayahs.isNotEmpty()) {
                        item(key = "banner") {
                            SurahBanner(arabicTitle)
                        }
                    }

                    if (hasBismillah) {
                        item(key = "bismillah") {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Serif,
                                color = MushafInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }

                    if (state.fadeLevel == 1) {
                        val playingId = if (state.isPlayingAudio) {
                            state.ayahs.getOrNull(state.activeAyahIndex)?.id
                        } else null

                        itemsIndexed(state.ayahs, key = { _, a -> a.id }) { _, ayah ->
                            ReadAyahRow(
                                ayah = ayah,
                                isBookmarked = ayah.id == state.bookmarkedAyahId,
                                isPlaying = ayah.id == playingId,
                                onBookmark = { viewModel.toggleBookmark(ayah) }
                            )
                            HorizontalDivider(color = MushafGold.copy(alpha = 0.25f), thickness = 0.8.dp)
                        }
                    } else {
                        itemsIndexed(state.ayahs, key = { _, ayah -> ayah.id }) { ayahIndex, ayah ->
                            CleanAyahRow(
                                ayah = ayah,
                                isActive = ayahIndex == state.activeAyahIndex,
                                fadeLevel = state.fadeLevel,
                                isRevealed = ayah.id in state.revealedAyahIds,
                                isMastered = ayah.id in state.masteredAyahIds,
                                isWeak = ayah.id in state.weakAyahIds,
                                onClick = { viewModel.onAyahClick(ayahIndex, ayah.id) },
                                onGotIt = { viewModel.markAyahResult(ayah.id, ayahIndex, gotIt = true) },
                                onMissed = { viewModel.markAyahResult(ayah.id, ayahIndex, gotIt = false) }
                            )
                            HorizontalDivider(color = MushafGold.copy(alpha = 0.22f), thickness = 0.8.dp)
                        }
                    }
                }

                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = MushafEmerald,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahBanner(arabicName: String) {
    Surface(
        color = MushafEmerald,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, MushafGold),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = arabicName,
            color = Color.White,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun ReadAyahRow(
    ayah: Ayah,
    isBookmarked: Boolean,
    isPlaying: Boolean,
    onBookmark: () -> Unit
) {
    val text = buildAnnotatedString {
        append(ayah.uthmaniText.trim())
        append(" ")
        withStyle(SpanStyle(color = MushafEmerald, fontWeight = FontWeight.Bold)) {
            append("﴿${ayah.numberInSurah.toArabicDigits()}﴾")
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    isPlaying -> MushafGold.copy(alpha = 0.18f)
                    isBookmarked -> MushafEmerald.copy(alpha = 0.07f)
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onBookmark)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Stopped here",
            tint = if (isBookmarked) MushafGold else MushafInk.copy(alpha = 0.4f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = text,
                fontSize = 26.sp,
                lineHeight = 46.sp,
                fontFamily = FontFamily.Serif,
                color = MushafInk,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CleanAyahRow(
    ayah: Ayah,
    isActive: Boolean,
    fadeLevel: Int,
    isRevealed: Boolean,
    isMastered: Boolean,
    isWeak: Boolean,
    onClick: () -> Unit,
    onGotIt: () -> Unit,
    onMissed: () -> Unit
) {
    val firstWord = ayah.uthmaniText.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    isMastered -> SuccessTint.copy(alpha = 0.6f)
                    isWeak -> MistakeTint.copy(alpha = 0.6f)
                    isActive -> MushafPaperDarker.copy(alpha = 0.8f)
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (isRevealed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ayah.uthmaniText,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        fontFamily = FontFamily.Serif,
                        color = MushafInk,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AyahBadge(ayah.numberInSurah)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (fadeLevel == 2) {
                            Text(
                                text = "$firstWord ...",
                                fontSize = 23.sp,
                                fontFamily = FontFamily.Serif,
                                color = MushafEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Surface(
                            color = MushafPaperDarker,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Recite & tap to check",
                                fontSize = 12.sp,
                                color = MushafInk.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AyahBadge(ayah.numberInSurah)
                }
            }
        }

        if (fadeLevel > 1 && isRevealed && isActive) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                OutlinedButton(
                    onClick = onMissed,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, MistakeInk)
                ) {
                    Text("✕ Save to Review", fontSize = 12.sp, color = MistakeInk)
                }
                Button(
                    onClick = onGotIt,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MushafEmerald)
                ) {
                    Text("✓ Got It", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun AyahBadge(number: Int) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MushafPaperDarker)
            .border(1.2.dp, MushafGold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toArabicDigits(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MushafEmerald,
            softWrap = false
        )
    }
}

private fun Int.toArabicDigits(): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.toString().map { digits[it - '0'] }.joinToString("")
}