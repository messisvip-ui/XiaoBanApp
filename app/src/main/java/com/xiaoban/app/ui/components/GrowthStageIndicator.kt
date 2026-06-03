package com.xiaoban.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 成长阶段指示器组件
 * 4 个阶段图标横排，用连线串联，当前阶段高亮并带脉冲动画
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val SoftGreen = Color(0xFF7BC67E)
private val SoftPink = Color(0xFFF2A7B3)
private val DarkBrown = Color(0xFF5D4037)
private val CompletedGreen = Color(0xFF7BC67E)
private val InactiveGray = Color(0xFFE0E0E0)
private val InactiveTextGray = Color(0xFFBDBDBD)

// ===================== 成长阶段数据定义 =====================

/**
 * 成长阶段数据
 */
data class GrowthStage(
    /** 阶段名称 */
    val name: String,
    /** 阶段描述 */
    val description: String,
    /** 阶段图标 */
    val icon: String,  // 使用 emoji 作为图标
    /** 阶段颜色 */
    val color: Color = WarmOrange
)

/**
 * 默认成长阶段列表（4 个阶段）
 */
val defaultGrowthStages = listOf(
    GrowthStage(
        name = "种子",
        description = "刚刚开始的旅程",
        icon = "\uD83C\uDF30",   // 🌰
        color = Color(0xFF8D6E63)
    ),
    GrowthStage(
        name = "萌芽",
        description = "逐渐建立连接",
        icon = "\uD83C\uDF31",   // 🌱
        color = SoftGreen
    ),
    GrowthStage(
        name = "成长",
        description = "稳定互动中",
        icon = "\uD83C\uDF3F",   // 🌿
        color = Color(0xFF4CAF50)
    ),
    GrowthStage(
        name = "绽放",
        description = "深厚的情感纽带",
        icon = "\uD83C\uDF3B",   // 🌻
        color = WarmOrange
    )
)

// ===================== GrowthStageIndicator =====================

/**
 * 成长阶段指示器
 * 4 个阶段图标横排，用连线串联，当前阶段高亮并带脉冲动画
 *
 * @param currentStage 当前阶段索引（0-3）
 * @param modifier 修饰符
 * @param stages 阶段列表（默认 4 个）
 */
@Composable
fun GrowthStageIndicator(
    currentStage: Int,
    modifier: Modifier = Modifier,
    stages: List<GrowthStage> = defaultGrowthStages
) {
    // 脉冲动画 - 用于当前阶段
    val infiniteTransition = rememberInfiniteTransition(label = "growth_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // 光晕动画
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        stages.forEachIndexed { index, stage ->
            val isCompleted = index < currentStage
            val isCurrent = index == currentStage
            val isFuture = index > currentStage

            // 阶段图标和标签
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 光晕效果（仅当前阶段）
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (isCurrent) {
                        // 脉冲光晕
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    stage.color.copy(alpha = glowAlpha * 0.2f),
                                    CircleShape
                                )
                        )
                    }

                    // 阶段图标容器
                    val iconBgColor = when {
                        isCompleted -> CompletedGreen
                        isCurrent -> stage.color
                        else -> Color(0xFFF5F5F5)
                    }
                    val iconBorderColor = when {
                        isCompleted -> CompletedGreen
                        isCurrent -> stage.color
                        else -> InactiveGray
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .then(
                                if (isCurrent) Modifier.scale(pulseScale) else Modifier
                            )
                            .border(
                                width = if (isCurrent) 3.dp else 2.dp,
                                color = iconBorderColor,
                                shape = CircleShape
                            )
                            .background(iconBgColor, CircleShape)
                            .shadow(
                                elevation = if (isCurrent) 6.dp else 0.dp,
                                shape = CircleShape,
                                ambientColor = stage.color.copy(alpha = 0.3f),
                                spotColor = stage.color.copy(alpha = 0.3f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stage.icon,
                            fontSize = if (isCurrent) 24.sp else 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 阶段名称
                Text(
                    text = stage.name,
                    fontSize = 12.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isCompleted -> CompletedGreen
                        isCurrent -> stage.color
                        else -> InactiveTextGray
                    },
                    textAlign = TextAlign.Center
                )

                // 当前阶段显示描述
                if (isCurrent) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stage.description,
                        fontSize = 10.sp,
                        color = Color(0xFF9E9E9E),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 连接线（不在最后一个阶段后面显示）
            if (index < stages.size - 1) {
                val lineColor = if (index < currentStage) CompletedGreen else InactiveGray

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .padding(horizontal = 4.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(1.5.dp))
                        .background(lineColor)
                )
            }
        }
    }
}

// ===================== GrowthStageCard =====================

/**
 * 成长阶段卡片 - 包含阶段指示器和详细信息
 *
 * @param currentStage 当前阶段索引
 * @param modifier 修饰符
 * @param stages 阶段列表
 * @param petName 宠物名称
 */
@Composable
fun GrowthStageCard(
    currentStage: Int,
    modifier: Modifier = Modifier,
    stages: List<GrowthStage> = defaultGrowthStages,
    petName: String = "小橘"
) {
    androidx.compose.material3.Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 标题
            Text(
                text = "$petName 的成长",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBrown
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 阶段指示器
            GrowthStageIndicator(
                currentStage = currentStage,
                stages = stages
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 当前阶段详细信息
            if (currentStage in stages.indices) {
                val stage = stages[currentStage]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            stage.color.copy(alpha = 0.08f),
                            androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stage.icon,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "当前阶段：${stage.name}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = stage.color
                        )
                        Text(
                            text = stage.description,
                            fontSize = 12.sp,
                            color = Color(0xFF757575)
                        )
                    }
                }
            }
        }
    }
}
