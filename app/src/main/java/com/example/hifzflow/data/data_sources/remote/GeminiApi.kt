package com.example.hifzflow.data.data_sources.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface GeminiApi {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generate(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String,
        @Body body: GeminiRequest
    ): GeminiResponse
}

data class GeminiRequest(
    val systemInstruction: GeminiContent? = null,
    val contents: List<GeminiContent>,
    val generationConfig: GeminiConfig? = null
)

data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>? = null
)

data class GeminiPart(val text: String? = null)

data class GeminiConfig(
    val temperature: Float = 0.3f,
    val maxOutputTokens: Int = 1024
)

data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

data class GeminiCandidate(val content: GeminiContent? = null)