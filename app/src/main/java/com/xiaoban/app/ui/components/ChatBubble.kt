package com.xiaoban.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/**
 * 聊天气泡组件
 * 包含 UserBubble、PetBubble、TypingIndicator、OfflineMessageBubble
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val UserBubbleBlue = Color(0xFFE3F2FD)   // 用户气泡浅蓝色
private val PetBubbleCream = Color(0xFFFFF3E0)   // 宠物气泡奶油色
private val DarkBrown = Color(0xFF5D4037)
private val TextGray = Color(0xFF424242)
private val HintGray = Color(0xFF9E9E9E)
private val OfflineBorderColor = Color(0xFFBDBDBD)
private val OfflineBgColor = Color(0xFFF5F5F5)

// ===================== UserBubble =====================

/**
 * 用户消息气泡 - 靠右对齐，浅蓝色背景
 *
 * @param message 消息内容
 * @param modifier 修饰符
 * @param time 时间戳文字（如 "12:30"）
 * @param maxWidth 最大宽度比例
 */
@Composable
fun UserBubble(
    message: String,
    modifier: Modifier = Modifier,
    time: String? = null,
    maxWidth: Dp = 280.dp
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 4.dp // 右下角小圆角，标识消息方向
                    )
                )
                .background(UserBubbleBlue)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message,
                fontSize = 15.sp,
                color = TextGray,
                lineHeight = 22.sp
            )
        }

        // 时间戳
        if (time != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = time,
                fontSize = 11.sp,
                color = HintGray,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
    }
}

// ===================== PetBubble =====================

/**
 * 宠物消息气泡 - 靠左对齐，奶油色背景，带宠物小头像
 *
 * @param message 消息内容
 * @param modifier 修饰符
 * @param petAvatarUrl 宠物头像 URL（可选）
 * @param petName 宠物名称
 * @param time 时间戳文字
 * @param maxWidth 最大宽度
 */
@Composable
fun PetBubble(
    message: String,
    modifier: Modifier = Modifier,
    petAvatarUrl: String? = null,
    petSpecies: String = "cat",
    petName: String = "小橘",
    time: String? = null,
    maxWidth: Dp = 280.dp,
    isError: Boolean = false,
    onRetry: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 宠物小头像
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(PetBubbleCream),
            contentAlignment = Alignment.Center
        ) {
            if (petAvatarUrl != null) {
                AsyncImage(
                    model = petAvatarUrl,
                    contentDescription = "$petName 头像",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                PetAvatar(
                    species = petSpecies,
                    name = petName,
                    modifier = Modifier.size(36.dp),
                    backgroundColor = PetBubbleCream
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            // 宠物名称
            Text(
                text = petName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = WarmOrange,
                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
            )

            // 消息气泡
            Box(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .clip(
                        RoundedCornerShape(
                            topStart = 4.dp, // 左上角小圆角，标识消息方向
                            topEnd = 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp
                        )
                    )
                    .background(if (isError) PetBubbleCream.copy(alpha = 0.6f) else PetBubbleCream)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message,
                    fontSize = 15.sp,
                    color = TextGray,
                    lineHeight = 22.sp
                )
            }

            // 时间戳
            if (time != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = time,
                    fontSize = 11.sp,
                    color = HintGray,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // 错误重试按钮
            if (isError && onRetry != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onRetry() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "重发",
                        tint = WarmOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "点此重发",
                        fontSize = 12.sp,
                        color = WarmOrange
                    )
                }
            }

        }
    }
}

// ===================== TypingIndicator =====================

/**
 * 正在输入指示器 - 三个跳动的点
 * 带宠物头像，显示在聊天列表底部
 *
 * @param modifier 修饰符
 * @param petName 宠物名称
 * @param petAvatarUrl 宠物头像 URL
 */
@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier,
    petName: String = "小橘",
    petSpecies: String = "cat",
    petAvatarUrl: String? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    // 三个点的动画，错开时间
    val dot1Scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2Scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3Scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 宠物小头像
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(PetBubbleCream),
            contentAlignment = Alignment.Center
        ) {
            if (petAvatarUrl != null) {
                AsyncImage(
                    model = petAvatarUrl,
                    contentDescription = "$petName 头像",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                PetAvatar(
                    species = petSpecies,
                    name = petName,
                    modifier = Modifier.size(36.dp),
                    backgroundColor = PetBubbleCream
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = "$petName 正在输入...",
                fontSize = 12.sp,
                color = HintGray,
                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
            )

            // 气泡中的三个跳动点
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(PetBubbleCream)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 第一个点
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(dot1Scale)
                        .clip(CircleShape)
                        .background(WarmOrange.copy(alpha = 0.7f))
                )
                // 第二个点
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(dot2Scale)
                        .clip(CircleShape)
                        .background(WarmOrange.copy(alpha = 0.7f))
                )
                // 第三个点
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(dot3Scale)
                        .clip(CircleShape)
                        .background(WarmOrange.copy(alpha = 0.7f))
                )
            }
        }
    }
}

// ===================== OfflineMessageBubble =====================

/**
 * 离线消息气泡 - 虚线边框，"待回复"标记
 * 用于展示用户离线时宠物发送的消息
 *
 * @param message 消息内容
 * @param modifier 修饰符
 * @param petName 宠物名称
 * @param time 时间戳
 * @param maxWidth 最大宽度
 */
@Composable
fun OfflineMessageBubble(
    message: String,
    modifier: Modifier = Modifier,
    petName: String = "小橘",
    petSpecies: String = "cat",
    time: String? = null,
    maxWidth: Dp = 280.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 宠物小头像
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(OfflineBgColor),
            contentAlignment = Alignment.Center
        ) {
            PetAvatar(
                species = petSpecies,
                name = petName,
                modifier = Modifier.size(36.dp),
                backgroundColor = OfflineBgColor
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            // 宠物名称 + 离线标记
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = petName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = HintGray,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // "待回复" 标记
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarmOrange.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "待回复",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarmOrange
                    )
                }
            }

            // 虚线边框气泡
            Box(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .border(
                        width = 1.5.dp,
                        color = OfflineBorderColor,
                        shape = RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp
                        )
                    )
                    .background(
                        OfflineBgColor.copy(alpha = 0.5f),
                        RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message,
                    fontSize = 15.sp,
                    color = HintGray,
                    lineHeight = 22.sp
                )
            }

            // 时间戳
            if (time != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = time,
                    fontSize = 11.sp,
                    color = HintGray,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

        }
    }
}
