package com.likelion.onildo.ui.screen.write

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.likelion.onildo.ui.component.TrueFalseButtonRow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TilWriteScreen(
    viewModel: TilWriteViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val uiState by viewModel.uiState.collectAsState()
    val tilDetailState by viewModel.tilDetailState.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(tilDetailState) {
        Log.d("til", viewModel.tilId.toString())
        if(viewModel.tilId != null) {
            viewModel.getTilById(viewModel.tilId)
        }
    }

    LaunchedEffect(uiState) {
        // TIL 저장 완료 시
        if (uiState.isSaved) {
            Toast.makeText(context, "TIL 작성이 완료되었어요.", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
        // 필수 값 입력 않을 시 Toast 출력
        viewModel.uiEvent.collect { event ->
            when(event) {
                WriteUiEvent.writeTitle ->  {
                    Toast.makeText(context, "제목은 필수로 입력해야 합니다.", Toast.LENGTH_SHORT).show()
                }

                WriteUiEvent.writeLearned -> {
                    Toast.makeText(context, "오늘 배운 것은 필수로 입력해야 합니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TIL 작성") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로가기")
                    }
                },
            )
        }
    ) { padding ->
        // AI 분석 생성 시
        if (uiState.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AI가 분석 중입니다.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text("기다려 주세요..")
            }
        }
        else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("* 항목은 필수적으로 입력해야 합니다.")

                // 제목
                OutlinedTextField(
                    value = viewModel.title,
                    onValueChange = { viewModel.onTitleChange(it) },
                    label = { Text("제목 *") },
                    placeholder = { Text("오늘의 TIL 제목을 입력하세요") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // 오늘 배운 것
                OutlinedTextField(
                    value = viewModel.learned,
                    onValueChange = { viewModel.onLearnedChange(it) },
                    label = { Text("오늘 배운 것 *") },
                    placeholder = { Text("오늘 무엇을 배웠나요?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    maxLines = 10
                )

                // 어려웠던 점
                OutlinedTextField(
                    value = viewModel.difficulty,
                    onValueChange = { viewModel.onDifficultyChange(it) },
                    label = { Text("어려웠던 점") },
                    placeholder = { Text("어려웠던 부분이 있었나요?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 5
                )

                // 내일 할 일
                OutlinedTextField(
                    value = viewModel.tomorrow,
                    onValueChange = {viewModel.onTomorrowChange(it) },
                    label = { Text("내일 할 일") },
                    placeholder = { Text("내일은 무엇을 공부할 예정인가요?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(40.dp))

                // 저장, 취소 버튼
                TrueFalseButtonRow(
                    trueText = "저장",
                    trueOnClick = { viewModel.saveOrUpdateTil(context) },
                    falseText = "취소",
                    falseOnClick = { navController.popBackStack() }
                )

                // 에러 메시지
                uiState.error?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
