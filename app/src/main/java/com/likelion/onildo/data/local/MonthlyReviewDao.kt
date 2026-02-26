package com.likelion.onildo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface MonthlyReviewDao {
    @Query("SELECT * FROM monthlyreview WHERE month = :month")
    suspend fun getReview(month: String): MonthlyReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: MonthlyReviewEntity): Long

    @Update
    suspend fun updateReview(review: MonthlyReviewEntity)

    @Delete
    suspend fun deleteReview(review: MonthlyReviewEntity)

}