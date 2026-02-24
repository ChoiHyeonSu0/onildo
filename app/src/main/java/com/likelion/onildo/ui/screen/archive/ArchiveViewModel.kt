package com.likelion.onildo.ui.screen.archive

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likelion.onildo.data.local.MonthlyReviewEntity
import com.likelion.onildo.data.local.TilEntity
import com.likelion.onildo.data.repository.MonthlyReviewRepository
import com.likelion.onildo.data.repository.TilRepository
import com.likelion.onildo.model.MonthlyReview
import com.likelion.onildo.ui.screen.detail.DetailUiEvent
import com.likelion.onildo.util.getMonthRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed interface ArchiveState {
    data object Loading: ArchiveState
    data object ReviewEmpty: ArchiveState
    data object Generating: ArchiveState
    data class Success(val til: MonthlyReviewEntity): ArchiveState
    data class Error(val error: String): ArchiveState
}

sealed class ArchiveUiEvent {
    object noTils : ArchiveUiEvent()
}


@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val tilRepository: TilRepository,
    private val monthlyReviewRepository: MonthlyReviewRepository
): ViewModel() {
    private val _archiveState = MutableStateFlow<ArchiveState>(ArchiveState.Loading)
    val archiveState: StateFlow<ArchiveState> = _archiveState

    private val _selectedMillis = MutableStateFlow(System.currentTimeMillis())
    val selectedMillis: StateFlow<Long> = _selectedMillis

    private val _selectedMonth = MutableStateFlow("")
    val selectedMonth: StateFlow<String> = _selectedMonth

    var showDialog by mutableStateOf(false)
        private set

    private val _uiEvent = MutableSharedFlow<ArchiveUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    // 연도 변경 (delta: 1 또는 -1)
    fun changeYear(delta: Int) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = _selectedMillis.value
            add(Calendar.YEAR, delta)
        }
        _selectedMillis.value = calendar.timeInMillis
    }

    // 월 선택 (month: 1 ~ 12)
    fun selectMonth(month: Int) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = _selectedMillis.value
            set(Calendar.MONTH, month - 1)
        }
        _selectedMillis.value = calendar.timeInMillis
    }

    fun showDialog() {
        showDialog = true
    }

    fun dismissDialog() {
        showDialog = false
    }

    fun getMonthlyReview() {
        val formatter = SimpleDateFormat("yyyy/MM", Locale.getDefault())
        _selectedMonth.value = formatter.format(_selectedMillis.value)
        viewModelScope.launch {
            monthlyReviewRepository.getReview(_selectedMonth.value)
                .onSuccess { data ->
                    if(data != null) _archiveState.value = ArchiveState.Success(data)
                    else _archiveState.value = ArchiveState.ReviewEmpty
                }
                .onFailure { e ->
                    _archiveState.value = ArchiveState.Error("월간 회고를 불러오는 중 문제 발생: ${e.message}")
                }
        }
    }

    fun generateMonthlyReview() {
        _archiveState.value = ArchiveState.Generating
        viewModelScope.launch {
            runCatching {
                // 1. TIL 데이터 로드
                val monthRange = _selectedMillis.value.getMonthRange()
                val flowData = tilRepository.getTilsByDateRange(
                    monthRange.first, monthRange.second).getOrThrow()
                val tils = flowData.first() // Flow의 현재 리스트 추출

                if(tils.isEmpty()) {
                    _uiEvent.emit(ArchiveUiEvent.noTils)
                    _archiveState.value = ArchiveState.ReviewEmpty
                    return@launch
                }

                // 2. AI 월간 리뷰 생성
                val aiData = tilRepository.generateMonthlyReview(tils).getOrThrow()

                // 3. 엔티티 생성 및 DB 저장
                val entity = MonthlyReviewEntity(
                    month = _selectedMonth.value,
                    summary = aiData.summary,
                    strength = aiData.strength,
                    improve = aiData.improve,
                    cheerMessage = aiData.cheerMessage,
                )

                monthlyReviewRepository.insertReview(entity).getOrThrow()
                entity // 최종 성공 시 반환
            }.onSuccess { entity ->
                _archiveState.value = ArchiveState.Success(entity)
            }.onFailure { e ->
                val errorMsg = when (e) {
                    is IOException -> "네트워크 연결을 확인해주세요."
                    else -> "회고 생성 중 오류가 발생했습니다."
                }
                _archiveState.value = ArchiveState.Error(errorMsg)
                Log.e("choi", "Error in Monthly Review: ${e.message}", e)
            }
        }
    }
}