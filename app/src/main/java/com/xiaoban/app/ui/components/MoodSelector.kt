package com.xiaoban.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 心情选择器组件
 * 6 个 emoji 按钮横排，选中时放大弹跳动画 + 橘色边框高亮
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val DarkBrown = Color(0xFF5D4037)
private val LightBg = Color(0xFFF9F9F9)

// ===================== 心情数据定义 =====================

/**
 * 心情选项数据
 */
data class MoodOption(
    /** 心情 emoji */
    val emoji: String,
    /** 心情标签 */
    val label: String,
    /** 心情分值（用于后续数据处理） */
    val score: Int
)

/**
 * 默认心情选项列表
 */
val defaultMoodOptions = listOf(
    MoodOption("\uD83D\uDE0A", "开心", 5),     // 😊
    MoodOption("\uD83E\uDD70", "幸福", 6),     // 🥰
    MoodOption("\uD83D\uDE0C", "平静", 4),     // 😌
    MoodOption("\uD83D\uDE14", "低落", 2),     // 😔
    MoodOption("\uD83D\uDE22", "难过", 1),     // 😢
    MoodOption("\uD83D\uDE24", "烦躁", 1)      // 😤
)

// ===================== MoodSelector =====================

/**
 * 心情选择器组件
 * 6 个 emoji 按钮横排，选中时放大弹跳动画 + 橘色边框高亮
 *
 * @param selectedIndex 当前选中的心情索引（-1 表示无选中）
 * @param onMoodSelected 选中回调，传入选中的索引和心情数据
 * @param modifier 修饰符
 * @param moodOptions 心情选项列表（默认 6 个）
 */
@Composable
fun MoodSelector(
    selectedIndex: Int,
    onMoodSelected: (Int, MoodOption) -> Unit,
    modifier: Modifier = Modifier,
    moodOptions: List<MoodOption> = defaultMoodOptions
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        moodOptions.forEachIndexed { index, mood ->
            MoodEmojiButton(
                mood = mood,
                isSelected = index == selectedIndex,
                onClick = { onMoodSelected(index, mood) }
            )
        }
    }
}

/**
 * 单个心情 emoji 按钮
 * 选中时有放大弹跳动画 + 橘色边框
 */
@Composable
private fun MoodEmojiButton(
    mood: MoodOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // 弹跳缩放动画
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.25f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mood_scale"
    )

    val borderColor = if (isSelected) WarmOrange else Color.Transparent
    val bgColor = if (isSelected) WarmOrange.copy(alpha = 0.08f) else LightBg

    androidx.compose.foundation.layout.Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(bgColor, CircleShape)
                .border(
                    width = if (isSelected) 2.5.dp else 0.dp,
                    color = borderColor,
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = mood.emoji,
                fontSize = 28.sp
            )
        }

        Spacer(modifier = Modifier.size(6.dp))

        // 心情标签
        Text(
            text = mood.label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) WarmOrange else Color(0xFF9E9E9E)
        )
    }
}

// ===================== MoodSelectorWithTitle =====================

/**
 * 带标题的心情选择器
 *
 * @param title 标题文字
 * @param selectedIndex 当前选中索引
 * @param onMoodSelected 选中回调
 * @param modifier 修饰符
 * @param subtitle 副标题
 */
@Composable
fun MoodSelectorWithTitle(
    title: String,
    selectedIndex: Int,
    onMoodSelected: (Int, MoodOption) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = Color(0xFF9E9E9E)
            )
        }

        Spacer(modifier = Modifier.size(16.dp))

        MoodSelector(
            selectedIndex = selectedIndex,
            onMoodSelected = onMoodSelected
        )
    }
}
