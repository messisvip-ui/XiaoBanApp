package com.xiaoban.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 话题标签组件
 * 横向可滚动的 Chip 列表，用于树洞页面的快捷话题
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val SoftGreen = Color(0xFF7BC67E)
private val SoftPink = Color(0xFFF2A7B3)
private val DarkBrown = Color(0xFF5D4037)
private val ChipBg = Color(0xFFF5F5F5)
private val ChipText = Color(0xFF757575)

// ===================== 话题数据定义 =====================

/**
 * 话题标签数据
 */
data class TopicChip(
    /** 话题文字 */
    val label: String,
    /** 话题 emoji 前缀（可选） */
    val emoji: String? = null,
    /** 话题 ID（用于数据绑定） */
    val id: String = label
)

/**
 * 默认话题列表
 */
val defaultTopics = listOf(
    TopicChip("工作压力", "\uD83D\uDCBC"),       // 💼
    TopicChip("课堂烦恼", "\uD83D\uDCDA"),       // 📚
    TopicChip("人际关系", "\uD83E\uDD1D"),       // 🤝
    TopicChip("自我成长", "\uD83C\uDF31"),       // 🌱
    TopicChip("睡眠问题", "\uD83C\uDF19"),       // 🌙
    TopicChip("情绪管理", "\uD83C\uDF08"),       // 🌈
    TopicChip("职业倦怠", "\uD83D\uDD25"),       // 🔥
    TopicChip("生活琐事", "\u2615"),             // ☕
    TopicChip("感恩日记", "\uD83D\uDC95"),       // 💕
    TopicChip("正念冥想", "\uD83E\uDDD8")        // 🧘
)

// ===================== TopicChips =====================

/**
 * 话题标签组件 - 横向可滚动的 Chip 列表
 * 用于树洞页面的快捷话题选择
 *
 * @param topics 话题列表
 * @param selectedTopicIds 当前选中的话题 ID 集合（支持多选）
 * @param onTopicToggle 话题选中/取消选中回调
 * @param modifier 修饰符
 * @param multiSelect 是否支持多选
 */
@Composable
fun TopicChips(
    topics: List<TopicChip>,
    selectedTopicIds: Set<String>,
    onTopicToggle: (TopicChip, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    multiSelect: Boolean = true
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(topics) { topic ->
            val isSelected = topic.id in selectedTopicIds

            TopicChipItem(
                topic = topic,
                isSelected = isSelected,
                onClick = {
                    if (multiSelect) {
                        onTopicToggle(topic, !isSelected)
                    } else {
                        // 单选模式：先清除其他选中
                        onTopicToggle(topic, true)
                    }
                }
            )
        }
    }
}

/**
 * 话题标签组件 - 单选版本
 *
 * @param topics 话题列表
 * @param selectedTopicId 当前选中的话题 ID（null 表示无选中）
 * @param onTopicSelected 选中回调
 * @param modifier 修饰符
 */
@Composable
fun TopicChipsSingleSelect(
    topics: List<TopicChip>,
    selectedTopicId: String?,
    onTopicSelected: (TopicChip) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(topics) { topic ->
            val isSelected = topic.id == selectedTopicId

            TopicChipItem(
                topic = topic,
                isSelected = isSelected,
                onClick = { onTopicSelected(topic) }
            )
        }
    }
}

// ===================== TopicChipItem =====================

/**
 * 单个话题 Chip 组件
 * 选中时橘色背景 + 白色文字，未选中时灰色背景 + 灰色文字
 */
@Composable
private fun TopicChipItem(
    topic: TopicChip,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // 颜色动画
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) WarmOrange else ChipBg,
        animationSpec = tween(durationMillis = 200),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else ChipText,
        animationSpec = tween(durationMillis = 200),
        label = "chip_text"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) WarmOrange else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "chip_border"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor, RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (topic.emoji != null) {
                Text(
                    text = topic.emoji,
                    fontSize = 14.sp
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
            Text(
                text = topic.label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

// ===================== TopicChipsSection =====================

/**
 * 带标题的话题标签区域
 *
 * @param title 区域标题
 * @param topics 话题列表
 * @param selectedTopicIds 选中的话题 ID 集合
 * @param onTopicToggle 选中/取消回调
 * @param modifier 修饰符
 */
@Composable
fun TopicChipsSection(
    title: String,
    topics: List<TopicChip>,
    selectedTopicIds: Set<String>,
    onTopicToggle: (TopicChip, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        TopicChips(
            topics = topics,
            selectedTopicIds = selectedTopicIds,
            onTopicToggle = onTopicToggle
        )
    }
}
