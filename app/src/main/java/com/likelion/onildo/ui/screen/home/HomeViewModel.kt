package com.likelion.onildo.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likelion.onildo.data.local.TilEntity
import com.likelion.onildo.data.repository.TilRepository
import com.likelion.onildo.util.setTilListByDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


sealed interface TilListState {
    data object Loading: TilListState
    data class Success(val tilList: StateFlow<Map<String, List<TilEntity>>>): TilListState
    data class Error(val error: String): TilListState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TilRepository
): ViewModel() {
    private val _tilListState = MutableStateFlow<TilListState>(TilListState.Loading)
    val tilListState: StateFlow<TilListState> = _tilListState

    fun getTilList() {
        viewModelScope.launch {
            _tilListState.value = TilListState.Loading
            repository.getAllTils()
                .onSuccess { flowData ->
                    // 날짜 별
                    val groupedStateFlow = flowData
                        .map { list ->
                            list.groupBy { it.createdAt.setTilListByDate() }
                        }
                        .stateIn(
                            scope = viewModelScope,
                            started = SharingStarted.WhileSubscribed(5000),
                            initialValue = emptyMap()
                        )
                    _tilListState.value = TilListState.Success(groupedStateFlow)
                }
                .onFailure {
                    _tilListState.value = TilListState.Error("데이터 로딩 중 오류 발생")
                }
        }
    }

    fun deleteTil(til: TilEntity) {
        viewModelScope.launch {
            repository.deleteTil(til)
        }
    }
}