package com.xiaoban.app.ui.screens.mood

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 心情趋势页面
 *
 * 展示最近 7/14/30 天的心情变化趋势。
 * 使用 Compose Canvas 自绘折线图，不依赖第三方图表库。
 * 包含趋势线、数据点、统计卡片和心情分布。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodTrendScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoodTrendViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("心情趋势") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }
            state.scores.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "还没有心情记录",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "每天记录心情后，这里会显示趋势图",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp)
                ) {
                    // 统计卡片行
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MoodStatCard(
                            label = "平均心情",
                            value = String.format("%.1f", state.averageScore),
                            modifier = Modifier.weight(1f)
                        )
                        MoodStatCard(
                            label = "最高心情",
                            value = "${state.maxScore}",
                            modifier = Modifier.weight(1f)
                        )
                        MoodStatCard(
                            label = "记录天数",
                            value = "${state.scores.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 折线图卡片
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "近 ${state.scores.size} 天趋势",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            MoodLineChart(
                                scores = state.scores,
                                labels = state.labels,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 心情分布
                    if (state.distribution.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "心情分布",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                state.distribution.forEach { (label, count) ->
                                    MoodDistributionRow(
                                        label = label,
                                        count = count,
                                        total = state.scores.size,
                                        color = moodColorForLabel(label)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MoodLineChart(
    scores: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    if (scores.isEmpty()) return
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val minScore = 1
    val maxScore = 6

    Canvas(modifier = modifier) {
        val chartLeft = 24.dp.toPx()
        val chartTop = 12.dp.toPx()
        val chartRight = size.width - 12.dp.toPx()
        val chartBottom = size.height - 28.dp.toPx()
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop

        // 水平网格线 (分数 1-6)
        for (i in 0..5) {
            val y = chartTop + chartHeight * (5 - i) / 5f
            drawLine(
                color = gridColor,
                start = Offset(chartLeft, y),
                end = Offset(chartRight, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (scores.size == 1) {
            val x = chartLeft + chartWidth / 2
            val y = chartTop + chartHeight * (maxScore - scores[0]) / (maxScore - minScore).toFloat()
            drawCircle(color = dotColor, radius = 6.dp.toPx(), center = Offset(x, y))
            drawCircle(
                color = dotColor.copy(alpha = 0.25f),
                radius = 12.dp.toPx(),
                center = Offset(x, y)
            )
            return@Canvas
        }

        // 数据点
        val points = scores.mapIndexed { index, score ->
            val x = chartLeft + chartWidth * index / (scores.size - 1).toFloat()
            val y = chartTop + chartHeight * (maxScore - score) / (maxScore - minScore).toFloat()
            Offset(x, y)
        }

        // 填充区域
        if (points.size >= 2) {
            val fillPath = Path().apply {
                moveTo(points.first().x, chartBottom)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, chartBottom)
                close()
            }
            drawPath(path = fillPath, color = lineColor.copy(alpha = 0.08f))
        }

        // 折线
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 数据点圆
        points.forEach { point ->
            drawCircle(color = dotColor, radius = 5.dp.toPx(), center = point)
            drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun MoodDistributionRow(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$count 天",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.size(8.dp))
        val progress = if (total > 0) count.toFloat() / total else 0f
        Box(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

private fun moodColorForLabel(label: String): Color = when (label) {
    "开心" -> Color(0xFFF5A623)
    "平静" -> Color(0xFF5BA0D0)
    "疲惫" -> Color(0xFF8E8E93)
    "焦虑" -> Color(0xFFE07B5A)
    "难过" -> Color(0xFF6B7DB3)
    "生气" -> Color(0xFFD94A4A)
    else -> Color(0xFF8E8E93)
}
