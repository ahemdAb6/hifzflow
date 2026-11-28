package com.example.hifzflow.data.data_sources.remote

import com.example.hifzflow.data.data_sources.remote.dto.SurahDetailResponseDto
import com.example.hifzflow.data.data_sources.remote.dto.SurahListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface QuranApi {

    @GET("surah")
    suspend fun getSurahs(): SurahListResponseDto

    @GET("surah/{surahNumber}/quran-uthmani")
    suspend fun getSurahUthmani(
        @Path("surahNumber") surahNumber: Int
    ): SurahDetailResponseDto
}