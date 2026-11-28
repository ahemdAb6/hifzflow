package com.example.hifzflow.ui.surah_list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.hifzflow.domain.models.ReadingBookmark
import com.example.hifzflow.domain.models.Surah
import com.example.hifzflow.ui.Screen

private val MushafPaper = Color(0xFFFBF6EA)
private val MushafPaperDarker = Color(0xFFF3EAD3)
private val MushafGold = Color(0xFFB68A2D)
private val MushafEmerald = Color(0xFF0D5C46)
private val MushafInk = Color(0xFF1F1D18)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahListScreen(
    navController: NavController,
    viewModel: SurahListViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    LaunchedEffect(Unit) {
        viewModel.refreshWeakCount()
        viewModel.refreshBookmark()
    }

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafEmerald,
                    titleContentColor = Color.White
                ),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("HifzFlow", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Text(
                            "القرآن الكريم",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            color = MushafGold
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = MushafEmerald,
                    indicatorColor = MushafEmerald,
                    unselectedIconColor = MushafInk.copy(alpha = 0.6f),
                    unselectedTextColor = MushafInk.copy(alpha = 0.6f)
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Filled.MenuBook, contentDescription = null) },
                    label = { Text("Surahs") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Screen.DailyReviewScreen.route) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (state.weakAyahCount > 0) {
                                    Badge(containerColor = MushafGold, contentColor = Color.White) {
                                        Text("${state.weakAyahCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null)
                        }
                    },
                    label = { Text("Review") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(Screen.ChatScreen.route) },
                    icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
                    label = { Text("AI") },
                    colors = itemColors
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MushafPaper)
        ) {
            state.bookmark?.let { b ->
                ContinueCard(b) {
                    navController.navigate(Screen.RecitationScreen.route + "/${b.surahNumber}")
                }
            }

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Search Surah by name or number...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MushafEmerald) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MushafEmerald,
                    unfocusedBorderColor = MushafGold.copy(alpha = 0.6f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Meccan", "Medinan").forEach { filter ->
                    FilterChip(
                        selected = state.revelationFilter == filter,
                        onClick = { viewModel.onFilterChange(filter) },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MushafEmerald,
                            selectedLabelColor = Color.White,
                            containerColor = MushafPaperDarker,
                            labelColor = MushafInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.revelationFilter == filter,
                            borderColor = MushafGold.copy(alpha = 0.5f),
                            selectedBorderColor = MushafEmerald
                        )
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (state.surahs.isNotEmpty()) {
                    Text(
                        text = "${state.filteredSurahs.size} Surahs",
                        fontSize = 12.sp,
                        color = MushafInk.copy(alpha = 0.6f)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.filteredSurahs, key = { it.number }) { surah ->
                        SurahItemCard(surah = surah) {
                            navController.navigate(Screen.RecitationScreen.route + "/${surah.number}")
                        }
                    }
                }

                if (state.error.isNotBlank()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.error, color = Color(0xFFB71C1C))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.getSurahs() },
                            colors = ButtonDefaults.buttonColors(containerColor = MushafEmerald)
                        ) { Text("Retry") }
                    }
                }

                if (state.isLoading) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MushafEmerald)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(state.statusText, color = MushafEmerald, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueCard(bookmark: ReadingBookmark, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        color = MushafEmerald,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MushafGold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MushafGold)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Continue where you left off",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    "${bookmark.surahName} • Ayah ${bookmark.ayahNumber}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 17.sp
                )
            }
            Surface(color = MushafGold, shape = RoundedCornerShape(10.dp)) {
                Text(
                    "Resume",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun SurahItemCard(surah: Surah, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MushafPaperDarker)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, MushafGold),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${surah.number}", fontWeight = FontWeight.Bold, color = MushafEmerald)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(surah.englishName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MushafInk)
                Text(
                    text = "${surah.revelationType} • ${surah.numberOfAyahs} Ayahs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MushafInk.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { surah.unlockedFadeLevel.coerceIn(1, 3) / 3f },
                        modifier = Modifier
                            .width(80.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MushafEmerald,
                        trackColor = MushafPaperDarker
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Level ${surah.unlockedFadeLevel.coerceIn(1, 3)}/3",
                        fontSize = 11.sp,
                        color = MushafGold
                    )
                }
            }

            Text(
                text = surah.arabicName,
                fontSize = 22.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MushafEmerald
            )
        }
    }
}