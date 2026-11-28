package com.example.hifzflow.domain.use_cases

import com.example.hifzflow.common.Resource
import com.example.hifzflow.data.repositories.QuranRepository
import com.example.hifzflow.domain.models.WeakAyahReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetWeakReviewsUseCase @Inject constructor(
    private val repository: QuranRepository
) {
    operator fun invoke(): Flow<Resource<List<WeakAyahReview>>> = flow {
        try {
            emit(Resource.Loading())
            val reviews = repository.getWeakAyahReviews()
            emit(Resource.Success(reviews))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to load weak spots"))
        }
    }
}