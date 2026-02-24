package com.likelion.onildo.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Long.setTilListByDate(): String {
    // 작성 TIL 날짜 문자열 생성
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val tilDay = formatter.format(Date(this))

    // 오늘, 어제 날짜 문자열 생성
    val today = formatter.format(Date(System.currentTimeMillis()))

    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = formatter.format(calendar.time)

    if(tilDay == today) return "오늘"
    else if(tilDay == yesterday) return "어제"
    else return tilDay
}

fun Long.setBottomAxis(): String {
    val formatter = SimpleDateFormat("MM/dd", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.getMonthRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = this@getMonthRange
    }

    // 1. 해당 달의 시작 (1일 00:00:00.000)
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfMonth = calendar.timeInMillis

    // 2. 해당 달의 마지막 (말일 23:59:59.999)
    // 다음 달 1일에서 1밀리초를 빼는 방식이 가장 정확합니다.
    calendar.add(Calendar.MONTH, 1)
    calendar.add(Calendar.MILLISECOND, -1)
    val endOfMonth = calendar.timeInMillis

    return Pair(startOfMonth, endOfMonth)
}