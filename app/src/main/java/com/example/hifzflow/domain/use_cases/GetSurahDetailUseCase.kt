package com.example.hifzflow.domain.use_cases

import com.example.hifzflow.common.Resource
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.domain.models.Ayah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class GetSurahDetailUseCase @Inject constructor(
    private val repository: QuranRepository
) {
    operator fun invoke(surahNumber: Int): Flow<Resource<List<Ayah>>> = flow {
        try {
            emit(Resource.Loading())
            val ayahs = repository.getSurahAyahs(surahNumber)
            emit(Resource.Success(ayahs))
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "HTTP error occurred"))
        } catch (e: IOException) {
            emit(Resource.Error("Couldn't reach server. Check your internet connection."))
        }
    }
}