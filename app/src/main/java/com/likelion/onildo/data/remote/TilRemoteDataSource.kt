package com.likelion.onildo.data.remote

import android.util.Log
import com.google.gson.Gson
import com.likelion.onildo.BuildConfig
import com.likelion.onildo.data.dto.ApiRequest
import com.likelion.onildo.data.local.TilEntity
import com.likelion.onildo.model.MonthlyReview
import com.likelion.onildo.model.TilAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TilRemoteDataSource @Inject constructor(
    private val apiService: OpenAIApiService,
    private val gson: Gson
) {
    suspend fun analyzeTil(
        title: String,
        learned: String,
        difficulty: String?,
        tomorrow: String?
    ): TilAnalysisResult {

        val prompt = """
    당신은 개발자 학습 코치입니다. 아래 TIL(Today I Learned) 내용을 분석해주세요.

    [TIL 내용]
    제목: $title
    오늘 배운 것: $learned
    어려웠던 점: ${difficulty ?: "없음"}
    내일 할 일: ${tomorrow ?: "없음"}

    [분석 요청]
    다음 형식의 JSON으로만 응답해주세요:
    {
        "emotion": "성취감/만족/평범/어려움/좌절 중 하나",
        "emotionScore": 1-5 사이 정수,
        "difficultyLevel": "쉬움/보통/어려움/매우 어려움 중 하나",
        "comment": "격려나 조언 한 문장 (20자 이내)"
    }
    """.trimIndent()

        return callOpenAI<TilAnalysisResult>(prompt)
    }

    suspend fun generateMonthlyReview(tilList: List<TilEntity>): MonthlyReview {
        if (tilList.isEmpty()) {
            throw Exception("월간 리뷰를 작성할 TIL이 없습니다.")
        }

        // 통계 계산
        val totalCount = tilList.size
        val avgEmotion = tilList.mapNotNull { it.emotionScore }.average()
        val emotionDistribution = tilList.mapNotNull { it.emotion }.groupingBy { it }.eachCount()
        val titles = tilList.map { it.title }

        val prompt = """
    당신은 따뜻한 개발 학습 코치입니다. 아래 월간 TIL 데이터를 바탕으로 회고 요약을 작성해주세요.

    [이번 달 학습 데이터]
    - 총 TIL 작성 수: ${totalCount}개
    - 평균 감정 점수: ${String.format("%.1f", avgEmotion)}/5
    - 감정 분포: $emotionDistribution
    - 학습 주제들: ${titles.joinToString(", ")}

    [작성 요청]
    다음 형식의 JSON으로만 응답해주세요:
    {
        "summary": "이번 달 학습 요약 (2-3문장)",
        "strength": "잘한 점 (1-2문장)",
        "improve": "개선할 점 (1-2문장)",
        "cheerMessage": "다음 달 응원 메시지 (1문장)",
    }
   
    친근하고 따뜻한 말투로 작성해주세요. 구체적인 숫자를 포함해주세요.
    """.trimIndent()

        return callOpenAI<MonthlyReview>(prompt)
    }

    private suspend inline fun <reified T> callOpenAI(prompt: String): T
    = withContext(Dispatchers.IO) {
        val requestBody = ApiRequest(
            model = "gpt-3.5-turbo",
            messages = listOf(mapOf("role" to "user", "content" to prompt)),
            max_tokens = 300,
            temperature = 0.7
        )

        val response = apiService.analyzeTil("Bearer ${BuildConfig.OPEN_API_KEY}", requestBody)

        if (response.isSuccessful) {
            val apiResponse = response.body()
            // choices가 비어있는지 안전하게 확인
            val content = apiResponse?.choices?.firstOrNull()?.message?.content
                ?: throw Exception("No content from OpenAI")
            // content 내의 JSON 문자열을 객체로 파싱
            return@withContext gson.fromJson(content, T::class.java)
        } else {
            val errorMsg = response.errorBody()?.string()
            throw Exception("API Error: $errorMsg")
        }
    }
}