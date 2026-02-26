package com.likelion.onildo.ui.screen.archive

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import java.util.Calendar
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.likelion.onildo.ui.theme.Purple80
import com.likelion.onildo.ui.theme.textBoldPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveScreen(
    navController: NavHostController,
    viewModel: ArchiveViewModel = hiltViewModel()
) {

    val selectedMillis by viewModel.selectedMillis.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val archiveState by viewModel.archiveState.collectAsState()

    // 밀리초를 기반으로 연도와 월 추출
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedMillis }
    val currentYear = calendar.get(Calendar.YEAR)
    val currentMonth = calendar.get(Calendar.MONTH) + 1
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getMonthlyReview()
        viewModel.uiEvent.collect { event ->
            when(event) {
                ArchiveUiEvent.noTils -> {
                    Toast.makeText(context, "월간 회고를 생성할 학습 내용이 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {

        // 1. 년월 선택 섹션
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "년월 선택",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(Purple80, RoundedCornerShape(8.dp))
                    .clickable(
                        onClick = {
                            viewModel.showDialog()
                        }
                    )
            ) {
                Text(
                    modifier = Modifier.padding(8.dp),
                    text = selectedMonth
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        when(val state = archiveState) {
            ArchiveState.Loading -> CircularProgressIndicator()
            // Empty State (중앙 아이콘 및 텍스트)
            is ArchiveState.ReviewEmpty -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .border(6.dp, Color(0xFF6750A4), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(6.dp)
                                .background(Color(0xFF6750A4), RoundedCornerShape(2.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "아직 생성된 월간 회고가 없어요.",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 회고 만들기 버튼
                    Button(
                        onClick = { viewModel.generateMonthlyReview() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text("회고 만들기", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // 월간 회고 생성 시
            is ArchiveState.Generating -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "월간 회고 생성 중...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                }
            }
            // 월간 회고 존재 시
            is ArchiveState.Success -> {
                Text(
                    text = "이번 달 학습 요약",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textBoldPurple
                )
                Text(state.til.summary)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "잘한 점",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textBoldPurple
                )
                Text(state.til.strength)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "개선할 점",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textBoldPurple
                )
                Text(state.til.improve)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "다음 달 응원 메시지",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textBoldPurple
                )
                Text(state.til.cheerMessage)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {

                    Button(
                        onClick = { viewModel.generateMonthlyReview(id = state.til.id) },
                        modifier = Modifier.size(width = 160.dp, height = 60.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = textBoldPurple),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text("회고 재생성", fontSize = 18.sp, color = Color.White)
                    }
                }

            }
            is ArchiveState.Error -> {
                Text(state.error)
            }
        }


        Spacer(modifier = Modifier.weight(1.5f))

        if(viewModel.showDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissDialog() }, // 바깥 클릭 시 닫기
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.getMonthlyReview()
                        viewModel.dismissDialog()
                    }) {
                        Text("확인")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissDialog() }) {
                        Text("취소")
                    }
                },
                title = { Text(text = "년월 선택") },
                text = {
                    Column {
                        // --- 연도 선택 헤더 ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.changeYear(-1) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "이전")
                            }
                            Text("${currentYear}년", style = MaterialTheme.typography.headlineMedium)
                            IconButton(onClick = { viewModel.changeYear(1) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "다음")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- 12개월 그리드 ---
                        LazyVerticalGrid(columns = GridCells.Fixed(3)) {
                            items((1..12).toList()) { month ->
                                val isSelected = currentMonth == month

                                Button(
                                    onClick = { viewModel.selectMonth(month) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("${month}월", color = if (isSelected) Color.White else Color.Black)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}