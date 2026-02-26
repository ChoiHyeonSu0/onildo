package com.likelion.onildo.ui.screen.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.likelion.onildo.ui.theme.Purple80
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.chart.line.lineSpec
import com.patrykandpatrick.vico.compose.component.lineComponent
import com.patrykandpatrick.vico.core.axis.AxisItemPlacer

@Composable
fun StatsScreen(
    navController: NavHostController,
    viewModel: StatsViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.analyzeChart()
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        val statsState by viewModel.statsState.collectAsState()
        val chartEntryModel by viewModel.chartEntryModel.collectAsState()
        val colChartViewModel by viewModel.colChartEntryModel.collectAsState()

        when(val state = statsState) {
            StatsState.Loading -> CircularProgressIndicator()
            is StatsState.Success ->  {
                Column() {
                    Text(
                        text = "최근 ${state.data.size}일동안 학습한 나의 감정 트렌드 차트에요.",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Chart(
                        chart = lineChart(
                            lines = listOf(
                                lineSpec(
                                    lineColor = Purple80
                                )
                            )
                        ),
                        model = chartEntryModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        startAxis = rememberStartAxis(
                            valueFormatter = { value, _ ->
                                when (value.toInt()) {
                                    1 -> "😢"
                                    2 -> "😓"
                                    3 -> "😐"
                                    4 -> "😊"
                                    5 -> "🎉"
                                    else -> ""
                                }
                            }
                        ),
                        bottomAxis = rememberBottomAxis(
                            valueFormatter = { value, _ ->
                                // x축에 시작 날짜 설정
                                state.data.keys.toList().getOrNull(value.toInt()) ?: ""
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "일주일 동안 학습한 내용의 난이도 차트에요.",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Chart(
                        chart = columnChart(
                            columns = listOf(
                                lineComponent(
                                    color = Purple80
                                )
                            )
                        ),
                        model = colChartViewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        startAxis = rememberStartAxis(
                            valueFormatter = { value, _ ->
                                val intValue = value.toInt()
                                if (intValue > 0 && value == intValue.toFloat()) intValue.toString() else ""
                            },
                            itemPlacer = AxisItemPlacer.Vertical.default(
                                // 눈금이 정수 값에 정확히 오도록 설정, 최대 값 5로 설정
                                maxItemCount = 6
                            )
                        ),
                        bottomAxis = rememberBottomAxis(
                            valueFormatter = { value, _ ->
                                val labels = listOf("쉬움", "보통", "어려움", "매우 어려움")
                                labels.getOrNull(value.toInt()) ?: ""
                            }
                        )
                    )

                }
            }
            is StatsState.Error -> Text(state.error)
        }

    }
}