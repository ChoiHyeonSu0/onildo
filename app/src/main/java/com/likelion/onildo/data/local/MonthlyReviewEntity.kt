package com.likelion.onildo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthlyreview")
data class MonthlyReviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val month: String = "2000/01", // 년월

    val summary: String,  // 이번달 학습 요약
    val strength: String,  // 잘한 점
    val improve: String,  // 개선할 점
    val cheerMessage: String  // 다음 달 응원 메시지
)