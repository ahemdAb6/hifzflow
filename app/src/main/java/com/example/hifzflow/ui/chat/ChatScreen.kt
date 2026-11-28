package com.example.hifzflow.ui.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.hifzflow.domain.models.ChatMessage

private val MushafPaper = Color(0xFFFBF6EA)
private val MushafPaperDarker = Color(0xFFF3EAD3)
private val MushafGold = Color(0xFFB68A2D)
private val MushafEmerald = Color(0xFF0D5C46)
private val MushafInk = Color(0xFF1F1D18)
private val ErrorInk = Color(0xFFB71C1C)

private val suggestions = listOf(
    "كيف أتوضأ خطوة بخطوة؟",
    "كيف أصلي ركعتين؟",
    "ما أفضل طريقة لحفظ القرآن وعدم نسيانه؟",
    "ما فضل سورة الملك؟"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavController,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.isLoading) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Scaffold(
        containerColor = MushafPaper,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MushafEmerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = { Text("المساعد التعليمي", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.messages.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clear() }) {
                            Text("مسح", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            )
        },
        bottomBar = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    color = MushafPaperDarker,
                    border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.4f)),
                    modifier = Modifier.imePadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("اسأل عن الصلاة، الوضوء، الحفظ...") },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MushafEmerald,
                                unfocusedBorderColor = MushafGold.copy(alpha = 0.6f),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = {
                                viewModel.send(input)
                                input = ""
                            },
                            enabled = input.isNotBlank() && !state.isLoading,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = MushafEmerald)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Text(
                    text = "مساعد تعليمي بالذكاء الاصطناعي وليس مفتياً. للفتاوى اسأل عالماً موثوقاً.",
                    fontSize = 11.sp,
                    color = MushafInk.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MushafPaperDarker.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )

                if (state.messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "السلام عليكم 👋",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MushafEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "اسألني عن أمور دينك أو عن حفظ القرآن",
                            color = MushafInk.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        suggestions.forEach { s ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { viewModel.send(s) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, MushafGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    s,
                                    modifier = Modifier.padding(14.dp),
                                    color = MushafEmerald,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(state.messages) { _, msg ->
                            MessageBubble(msg)
                        }
                        if (state.isLoading) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MushafEmerald
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("يكتب...", fontSize = 13.sp, color = MushafEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = when {
                msg.isError -> Color(0xFFFCE4E4)
                msg.isUser -> MushafEmerald
                else -> Color.White
            },
            shape = RoundedCornerShape(16.dp),
            border = if (msg.isUser) null else BorderStroke(1.dp, MushafGold.copy(alpha = 0.4f)),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = msg.text,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                color = when {
                    msg.isError -> ErrorInk
                    msg.isUser -> Color.White
                    else -> MushafInk
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}