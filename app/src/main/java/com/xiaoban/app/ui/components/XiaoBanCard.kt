package com.xiaoban.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 小伴卡片组件集合
 * 包含 InfoCard、StatusCard、AchievementBadge
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val SoftGreen = Color(0xFF7BC67E)
private val SoftPink = Color(0xFFF2A7B3)
private val DarkBrown = Color(0xFF5D4037)
private val LightGray = Color(0xFFF5F5F5)
private val CardShadowColor = Color(0x1A000000) // 轻阴影

// ===================== InfoCard =====================

/**
 * 通用信息卡片
 * 白色背景，轻阴影，圆角 16dp
 *
 * @param title 卡片标题
 * @param content 卡片内容文字
 * @param modifier 修饰符
 * @param icon 可选的标题图标
 * @param iconTint 图标颜色
 */
@Composable
fun InfoCard(
    title: String,
    content: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = WarmOrange
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = content,
                fontSize = 14.sp,
                color = Color(0xFF757575),
                lineHeight = 22.sp
            )
        }
    }
}

/**
 * 通用信息卡片（自定义内容版本）
 * 白色背景，轻阴影，圆角 16dp，内容区域可自定义
 *
 * @param title 卡片标题
 * @param modifier 修饰符
 * @param icon 可选的标题图标
 * @param iconTint 图标颜色
 * @param content 自定义内容 Composable
 */
@Composable
fun InfoCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = WarmOrange,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

// ===================== StatusCard =====================

/**
 * 状态展示卡片 - 用于宠物状态条
 * 带彩色进度条
 *
 * @param title 状态名称（如"心情"、"饥饿"、"精力"）
 * @param value 当前值（0-100）
 * @param color 进度条颜色
 * @param modifier 修饰符
 * @param icon 状态图标
 */
@Composable
fun StatusCard(
    title: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = color
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkBrown
                    )
                }
                Text(
                    text = "${value.coerceIn(0, 100)}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            // 彩色进度条
            LinearProgressIndicator(
                progress = { value.coerceIn(0, 100) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

// ===================== AchievementBadge =====================

/**
 * 成就徽章组件
 * 圆形，已解锁彩色/未解锁灰色，点击弹出详情
 *
 * @param name 成就名称
 * @param description 成就描述
 * @param isUnlocked 是否已解锁
 * @param modifier 修饰符
 * @param icon 成就图标
 * @param color 已解锁时的颜色
 * @param onShowDetail 点击查看详情回调
 */
@Composable
fun AchievementBadge(
    name: String,
    description: String,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    color: Color = WarmOrange,
    onShowDetail: (() -> Unit)? = null
) {
    var showDialog by remember { mutableStateOf(false) }

    val backgroundColor = if (isUnlocked) color.copy(alpha = 0.15f) else Color(0xFFF0F0F0)
    val borderColor = if (isUnlocked) color else Color(0xFFE0E0E0)
    val iconColor = if (isUnlocked) color else Color(0xFFBDBDBD)
    val textColor = if (isUnlocked) DarkBrown else Color(0xFF9E9E9E)

    // 缩放动画
    val scale by animateFloatAsState(
        targetValue = if (isUnlocked) 1f else 0.95f,
        animationSpec = tween(durationMillis = 200),
        label = "badge_scale"
    )

    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(enabled = onShowDetail != null) {
                showDialog = true
                onShowDetail?.invoke()
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .border(
                    width = 2.dp,
                    color = borderColor,
                    shape = CircleShape
                )
                .background(backgroundColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    modifier = Modifier.size(32.dp),
                    tint = iconColor
                )
            } else {
                Text(
                    text = if (isUnlocked) "\uD83C\uDFC6" else "\uD83D\uDD12",
                    fontSize = 28.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * 成就徽章详情对话框内容
 *
 * @param name 成就名称
 * @param description 成就描述
 * @param isUnlocked 是否已解锁
 * @param color 成就颜色
 * @param onDismiss 关闭回调
 */
@Composable
fun AchievementDetailContent(
    name: String,
    description: String,
    isUnlocked: Boolean,
    color: Color = WarmOrange,
    onDismiss: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    if (isUnlocked) color.copy(alpha = 0.15f) else Color(0xFFF0F0F0),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isUnlocked) "\uD83C\uDFC6" else "\uD83D\uDD12",
                fontSize = 40.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = name,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBrown
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isUnlocked) "已解锁" else "未解锁",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (isUnlocked) SoftGreen else Color(0xFF9E9E9E)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = description,
            fontSize = 14.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}
