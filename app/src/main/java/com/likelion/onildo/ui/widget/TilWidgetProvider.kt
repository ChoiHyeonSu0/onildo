package com.likelion.onildo.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.likelion.onildo.MainActivity
import com.likelion.onildo.data.local.TilEntity
import com.likelion.onildo.di.WidgetEntryPoint
import com.likelion.onildo.ui.component.toEmoji
import com.likelion.onildo.util.setTilListByDate
import dagger.hilt.android.EntryPointAccessors

class TilWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TilWidget()
}

class TilWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // 1. Hilt EntryPoint를 통해 Repository 인스턴스 획득
        val appContext = context.applicationContext
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            WidgetEntryPoint::class.java
        )
        val repository = entryPoint.repository()

        // 2. 데이터 가져오기 (단발성 호출)
        val latestTil = repository.getLatestTilSync()

        provideContent {
            TilWidgetContent(latestTil)
        }
    }
}

@Composable
private fun TilWidgetContent(til: TilEntity?) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(16.dp)
            .background(GlanceTheme.colors.surface)
            .cornerRadius(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 오늘 작성한 TIL일 경우 출력
        if (til != null && til.createdAt.setTilListByDate() == "오늘") {
            Text(
                text = til.emotion?.toEmoji() ?: "📝",
                style = TextStyle(fontSize = 32.sp)
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = til.title,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "오늘의 TIL",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = GlanceTheme.colors.onSurfaceVariant
                )
            )
        } else {
            Text(text = "📚", style = TextStyle(fontSize = 32.sp))
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = "오늘 TIL을 작성해보세요!",
                style = TextStyle(fontSize = 14.sp)
            )
        }
    }
}