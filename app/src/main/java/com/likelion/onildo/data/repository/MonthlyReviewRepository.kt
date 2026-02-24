package com.likelion.onildo.data.repository

import com.likelion.onildo.data.local.MonthlyReviewDao
import com.likelion.onildo.data.local.MonthlyReviewEntity
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

@ViewModelScoped
class MonthlyReviewRepository @Inject constructor(
    private val dao: MonthlyReviewDao
) {
    suspend fun getReview(month: String): Result<MonthlyReviewEntity?> =
        runCatching { dao.getReview(month) }

    suspend fun insertReview(review: MonthlyReviewEntity): Result<Long> =
        runCatching { dao.insertReview(review) }

    suspend fun updateReview(review: MonthlyReviewEntity) =
        runCatching { dao.updateReview(review) }

    suspend fun deleteReview(review: MonthlyReviewEntity) =
        runCatching { dao.deleteReview(review) }
}