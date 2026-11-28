package com.example.hifzflow.domain.use_cases

import android.util.Log
import com.example.hifzflow.common.Resource
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.domain.models.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class GetSurahsUseCase @Inject constructor(
    private val repository: QuranRepository
) {
    operator fun invoke(): Flow<Resource<List<Surah>>> = flow {
        try {
            Log.d("HIFZ_TEST", "1. Starting getSurahs")
            emit(Resource.Loading())
            val surahs = withTimeoutOrNull(8_000L) { withContext(Dispatchers.IO) {
                    repository.getSurahs()
                }
            }
            Log.d("HIFZ_TEST", "2. Result size = ${surahs?.size}")
            if (surahs != null) {
                emit(Resource.Success(surahs))
            } else {
                emit(Resource.Error("Timeout. Check internet and tap Retry."))
            }
        } catch (e: Exception) {
            Log.e("HIFZ_TEST", "3. Error: ${e.message}", e)
            emit(Resource.Error(e.localizedMessage ?: "Error loading Surahs"))
        }
    }
}