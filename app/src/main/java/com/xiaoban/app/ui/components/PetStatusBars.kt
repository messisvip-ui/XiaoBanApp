package com.xiaoban.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 宠物状态条组件
 * 包含 PetStatusBar（单个状态条）和 PetStatusPanel（三个状态条的组合面板）
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val SoftGreen = Color(0xFF7BC67E)
private val SoftPink = Color(0xFFF2A7B3)
private val SkyBlue = Color(0xFF64B5F6)
private val DarkBrown = Color(0xFF5D4037)
private val CardShadowColor = Color(0x1A000000)

// ===================== 状态类型定义 =====================

/**
 * 宠物状态类型枚举
 */
enum class PetStatusType(
    val label: String,
    val color: Color,
    val defaultIcon: ImageVector
) {
    /** 心情 - 柔绿 */
    MOOD("心情", SoftGreen, Icons.Default.Favorite),
    /** 饥渴 - 暖橘 */
    HUNGER("饱食", WarmOrange, Icons.Default.Star),
    /** 精力 - 淡粉 */
    ENERGY("精力", SoftPink, Icons.Default.ThumbUp)
}

// ===================== PetStatusBar =====================

/**
 * 单个宠物状态条组件
 * 彩色圆角进度条，带图标和百分比
 *
 * @param type 状态类型
 * @param value 当前值（0-100）
 * @param modifier 修饰符
 * @param showPercentage 是否显示百分比数字
 */
@Composable
fun PetStatusBar(
    type: PetStatusType,
    value: Int,
    modifier: Modifier = Modifier,
    showPercentage: Boolean = true
) {
    val clampedValue = value.coerceIn(0, 100)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 状态图标
        Icon(
            imageVector = type.defaultIcon,
            contentDescription = type.label,
            modifier = Modifier.size(20.dp),
            tint = type.color
        )

        Spacer(modifier = Modifier.width(8.dp))

        // 状态名称
        Text(
            text = type.label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DarkBrown,
            modifier = Modifier.width(36.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // 彩色进度条
        LinearProgressIndicator(
            progress = { clampedValue / 100f },
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = type.color,
            trackColor = type.color.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round
        )

        if (showPercentage) {
            Spacer(modifier = Modifier.width(8.dp))
            // 百分比数字
            Text(
                text = "$clampedValue%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = type.color,
                modifier = Modifier.width(40.dp)
            )
        }
    }
}

/**
 * 自定义图标版本的宠物状态条
 *
 * @param label 状态名称
 * @param value 当前值（0-100）
 * @param color 状态条颜色
 * @param icon 自定义图标
 * @param modifier 修饰符
 */
@Composable
fun PetStatusBar(
    label: String,
    value: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val clampedValue = value.coerceIn(0, 100)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = color
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DarkBrown,
            modifier = Modifier.width(36.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        LinearProgressIndicator(
            progress = { clampedValue / 100f },
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$clampedValue%",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.width(40.dp)
        )
    }
}

// ===================== PetStatusPanel =====================

/**
 * 宠物状态面板 - 三个状态条的组合面板
 * 包含心情、饱食、精力三个状态
 *
 * @param mood 心情值（0-100）
 * @param hunger 饱食值（0-100）
 * @param energy 精力值（0-100）
 * @param modifier 修饰符
 * @param petName 宠物名称（显示在面板标题）
 */
@Composable
fun PetStatusPanel(
    mood: Int,
    hunger: Int,
    energy: Int,
    modifier: Modifier = Modifier,
    petName: String = "小橘"
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 标题行
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$petName 的状态",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 心情状态条
            PetStatusBar(
                type = PetStatusType.MOOD,
                value = mood
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 饱食状态条
            PetStatusBar(
                type = PetStatusType.HUNGER,
                value = hunger
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 精力状态条
            PetStatusBar(
                type = PetStatusType.ENERGY,
                value = energy
            )
        }
    }
}

/**
 * 带低值警告动画的状态面板
 * 当某个状态值过低时，进度条会有闪烁警告效果
 *
 * @param mood 心情值
 * @param hunger 饱食值
 * @param energy 精力值
 * @param modifier 修饰符
 * @param petName 宠物名称
 * @param warningThreshold 警告阈值（低于此值闪烁）
 */
@Composable
fun PetStatusPanelWithWarning(
    mood: Int,
    hunger: Int,
    energy: Int,
    modifier: Modifier = Modifier,
    petName: String = "小橘",
    warningThreshold: Int = 20
) {
    val infiniteTransition = rememberInfiniteTransition(label = "warning")
    val warningAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "warning_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = CardShadowColor,
                spotColor = CardShadowColor
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "$petName 的状态",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBrown
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 心情 - 低值时闪烁
            PetStatusBar(
                type = PetStatusType.MOOD,
                value = mood,
                modifier = if (mood < warningThreshold) {
                    Modifier.fillMaxWidth().then(
                        Modifier.background(
                            SoftGreen.copy(alpha = (1f - warningAlpha) * 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                    )
                } else Modifier
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 饱食 - 低值时闪烁
            PetStatusBar(
                type = PetStatusType.HUNGER,
                value = hunger,
                modifier = if (hunger < warningThreshold) {
                    Modifier.fillMaxWidth().then(
                        Modifier.background(
                            WarmOrange.copy(alpha = (1f - warningAlpha) * 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                    )
                } else Modifier
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 精力 - 低值时闪烁
            PetStatusBar(
                type = PetStatusType.ENERGY,
                value = energy,
                modifier = if (energy < warningThreshold) {
                    Modifier.fillMaxWidth().then(
                        Modifier.background(
                            SoftPink.copy(alpha = (1f - warningAlpha) * 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                    )
                } else Modifier
            )
        }
    }
}
