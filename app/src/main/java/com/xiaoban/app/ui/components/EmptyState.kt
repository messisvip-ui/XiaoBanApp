package com.xiaoban.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 空状态组件
 * 包含 EmptyStateView 和几种预设空状态
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val DarkBrown = Color(0xFF5D4037)
private val TextGray = Color(0xFF757575)

// ===================== 空状态类型定义 =====================

/**
 * 预设空状态类型
 */
enum class EmptyStateType(
    val emoji: String,
    val title: String,
    val description: String
) {
    /** 还没有对话 */
    NO_CHAT(
        emoji = "\uD83D\uDC3E",
        title = "还没有对话",
        description = "和你的小伙伴打个招呼吧\n它一直在等你呢 ~"
    ),
    /** 还没有记录心情 */
    NO_MOOD(
        emoji = "\uD83D\uDCD3",
        title = "还没有心情记录",
        description = "记录今天的心情\n让小伙伴更懂你"
    ),
    /** 还没有成就 */
    NO_ACHIEVEMENT(
        emoji = "\uD83C\uDFC6",
        title = "还没有成就",
        description = "完成互动任务\n解锁更多成就徽章"
    )
}

// ===================== EmptyStateView =====================

/**
 * 空状态组件
 * 包含插图区域 + 标题 + 描述 + 可选操作按钮
 *
 * @param emoji 插图 emoji（用于无图片时的占位）
 * @param title 标题文字
 * @param description 描述文字
 * @param modifier 修饰符
 * @param actionText 操作按钮文字（为空时不显示按钮）
 * @param onAction 操作按钮点击回调
 */
@Composable
fun EmptyStateView(
    emoji: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 插图区域 - emoji 版本
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    WarmOrange.copy(alpha = 0.08f),
                    androidx.compose.foundation.shape.CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emoji,
                fontSize = 56.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 标题
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 描述
        Text(
            text = description,
            fontSize = 14.sp,
            color = TextGray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        // 操作按钮
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryGradientButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}

/**
 * 空状态组件（图片版本）
 * 使用自定义 Painter 作为插图
 *
 * @param illustration 插图 Painter
 * @param illustrationDescription 插图描述
 * @param title 标题文字
 * @param description 描述文字
 * @param modifier 修饰符
 * @param actionText 操作按钮文字
 * @param onAction 操作按钮点击回调
 */
@Composable
fun EmptyStateView(
    illustration: Painter,
    illustrationDescription: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 插图区域 - 图片版本
        Image(
            painter = illustration,
            contentDescription = illustrationDescription,
            modifier = Modifier.size(180.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 标题
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 描述
        Text(
            text = description,
            fontSize = 14.sp,
            color = TextGray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        // 操作按钮
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryGradientButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}

// ===================== 预设空状态快捷组件 =====================

/**
 * 空状态 - 还没有对话
 */
@Composable
fun NoChatEmptyState(
    modifier: Modifier = Modifier,
    onStartChat: (() -> Unit)? = null
) {
    EmptyStateView(
        emoji = EmptyStateType.NO_CHAT.emoji,
        title = EmptyStateType.NO_CHAT.title,
        description = EmptyStateType.NO_CHAT.description,
        modifier = modifier,
        actionText = "开始聊天",
        onAction = onStartChat
    )
}

/**
 * 空状态 - 还没有心情记录
 */
@Composable
fun NoMoodEmptyState(
    modifier: Modifier = Modifier,
    onRecordMood: (() -> Unit)? = null
) {
    EmptyStateView(
        emoji = EmptyStateType.NO_MOOD.emoji,
        title = EmptyStateType.NO_MOOD.title,
        description = EmptyStateType.NO_MOOD.description,
        modifier = modifier,
        actionText = "记录心情",
        onAction = onRecordMood
    )
}

/**
 * 空状态 - 还没有成就
 */
@Composable
fun NoAchievementEmptyState(
    modifier: Modifier = Modifier,
    onViewTasks: (() -> Unit)? = null
) {
    EmptyStateView(
        emoji = EmptyStateType.NO_ACHIEVEMENT.emoji,
        title = EmptyStateType.NO_ACHIEVEMENT.title,
        description = EmptyStateType.NO_ACHIEVEMENT.description,
        modifier = modifier,
        actionText = "查看任务",
        onAction = onViewTasks
    )
}
