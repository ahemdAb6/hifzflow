package com.example.hifzflow.domain.models

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isError: Boolean = false
)