package com.likelion.onildo.ui.screen.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likelion.onildo.data.local.TilEntity
import com.likelion.onildo.data.repository.TilRepository
import com.likelion.onildo.util.setBottomAxis
import com.likelion.onildo.util.setTilListByDate
import com.patrykandpatrick.vico.core.entry.ChartEntryModel
import com.patrykandpatrick.vico.core.entry.entryModelOf
import com.patrykandpatrick.vico.core.entry.entryOf
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

sealed interface StatsState {
    data object Loading: StatsState
    data class Success(val data: Map<String, List<TilEntity>>): StatsState
    data class Error(val error: String): StatsState
}


@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: TilRepository
): ViewModel() {
    private val _statsState = MutableStateFlow<StatsState>(StatsState.Loading)
    val statsState: StateFlow<StatsState> = _statsState

    private val _chartEntryModel = MutableStateFlow(entryModelOf(*emptyArray<Float>()))
    val chartEntryModel: StateFlow<ChartEntryModel> = _chartEntryModel.asStateFlow()

    private val _colChartEntryModel = MutableStateFlow(entryModelOf(*emptyArray<Float>()))
    val colChartEntryModel: StateFlow<ChartEntryModel> = _colChartEntryModel.asStateFlow()

    fun analyzeChart() {
        // 1주 전 날짜 데이터 생성
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startTime = calendar.timeInMillis

        viewModelScope.launch {
            repository.getTilsRecently(startTime)
                .onSuccess { flowData ->
                    flowData.collect { list ->
                        val groupedData = list.groupBy { it.createdAt.setBottomAxis() }

                        // 감정 트렌드 차트 모델 생성
                        _chartEntryModel.value = entryModelOf(
                            groupedData.values.mapIndexed { index, tilList ->
                                val avg = tilList.mapNotNull { it.emotionScore }.average()
                                entryOf(index.toFloat(), avg.toFloat())
                            }
                        )
                        // 난이도 차트 모델 생성
                        var colChartList = mutableListOf<Int>(0, 0, 0, 0)
                        groupedData.values.map { tilList ->
                            tilList.forEach {
                                when(it.difficultyLevel) {
                                    "쉬움" -> colChartList[0] += 1
                                    "보통" -> colChartList[1] += 1
                                    "어려움" -> colChartList[2] += 1
                                    "매우 어려움" -> colChartList[3] += 1
                                }
                            }
                        }
                        _colChartEntryModel.value = entryModelOf(
                            colChartList.mapIndexed { index, value ->
                                entryOf(index.toFloat(), value.toFloat())
                            }
                        )

                        _statsState.value = StatsState.Success(groupedData)
                    }

                }
                .onFailure { e ->
                    _statsState.value = StatsState.Error("차트 생성 중 오류 발생: $e")
                }
        }
    }
}