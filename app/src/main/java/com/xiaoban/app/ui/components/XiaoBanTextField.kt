package com.xiaoban.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 小伴输入框组件集合
 * 包含 BasicTextField（单行）、MultilineTextField（多行）、SearchTextField（搜索）
 */

// ===================== 配色常量 =====================

private val WarmOrange = Color(0xFFF5A623)
private val CreamWhite = Color(0xFFFFF8F0)
private val DarkBrown = Color(0xFF5D4037)
private val ErrorRed = Color(0xFFE53935)
private val HintGray = Color(0xFFBDBDBD)
private val BorderGray = Color(0xFFE0E0E0)
private val TextGray = Color(0xFF424242)

// ===================== XiaoBanBasicTextField =====================

/**
 * 圆角输入框 - 聚焦时橘色边框，带标签文字和错误提示
 *
 * @param value 输入值
 * @param onValueChange 值变化回调
 * @param label 标签文字
 * @param modifier 修饰符
 * @param hint 占位提示文字
 * @param errorMessage 错误信息（非空时显示红色错误提示）
 * @param enabled 是否可输入
 * @param singleLine 是否单行
 * @param keyboardType 键盘类型
 * @param imeAction 输入法操作按钮
 * @param onImeAction 点击输入法操作按钮的回调
 */
@Composable
fun XiaoBanBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hint: String = "",
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }

    // 边框颜色动画
    val borderColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> ErrorRed
            isFocused -> WarmOrange
            else -> BorderGray
        },
        animationSpec = tween(durationMillis = 200),
        label = "border_color"
    )

    // 标签颜色动画
    val labelColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> ErrorRed
            isFocused -> WarmOrange
            else -> Color(0xFF757575)
        },
        animationSpec = tween(durationMillis = 200),
        label = "label_color"
    )

    Column(modifier = modifier) {
        // 标签文字
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = labelColor,
            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
        )

        // 输入框
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(
                    width = 1.5.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
                .background(Color.White, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                },
            enabled = enabled,
            singleLine = singleLine,
            textStyle = TextStyle(
                fontSize = 15.sp,
                color = TextGray
            ),
            cursorBrush = SolidColor(WarmOrange),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onImeAction() },
                onSearch = { onImeAction() },
                onGo = { onImeAction() },
                onNext = { onImeAction() },
                onSend = { onImeAction() }
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = hint,
                            fontSize = 15.sp,
                            color = HintGray
                        )
                    }
                    innerTextField()
                }
            }
        )

        // 错误提示
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = ErrorRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

// ===================== MultilineTextField =====================

/**
 * 多行文本框 - 用于树洞输入和心情备注
 * 聚焦时橘色边框
 *
 * @param value 输入值
 * @param onValueChange 值变化回调
 * @param modifier 修饰符
 * @param label 标签文字
 * @param hint 占位提示文字
 * @param minHeight 最小高度
 * @param maxLines 最大行数
 * @param enabled 是否可输入
 */
@Composable
fun MultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    hint: String = "写下你的心情...",
    minHeight: Int = 120,
    maxLines: Int = 6,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) WarmOrange else BorderGray,
        animationSpec = tween(durationMillis = 200),
        label = "multiline_border_color"
    )

    Column(modifier = modifier) {
        // 可选标签
        if (label != null) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = if (isFocused) WarmOrange else Color(0xFF757575),
                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(minHeight.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.5.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                },
            enabled = enabled,
            singleLine = false,
            maxLines = maxLines,
            textStyle = TextStyle(
                fontSize = 15.sp,
                color = TextGray,
                lineHeight = 24.sp
            ),
            cursorBrush = SolidColor(WarmOrange),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = hint,
                            fontSize = 15.sp,
                            color = HintGray
                        )
                    }
                    innerTextField()
                }
            }
        )

        // 字数统计
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${value.length} 字",
            fontSize = 12.sp,
            color = HintGray,
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = 4.dp)
        )
    }
}

// ===================== SearchTextField =====================

/**
 * 搜索输入框 - 带搜索图标和清除按钮
 *
 * @param value 输入值
 * @param onValueChange 值变化回调
 * @param modifier 修饰符
 * @param hint 占位提示文字
 * @param onSearch 搜索回调
 */
@Composable
fun SearchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "搜索...",
    onSearch: (String) -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) WarmOrange else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "search_border_color"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .background(
                color = if (isFocused) Color.White else CreamWhite,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 16.dp, vertical = 0.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 搜索图标
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "搜索",
            modifier = Modifier.size(20.dp),
            tint = if (isFocused) WarmOrange else HintGray
        )

        Spacer(modifier = Modifier.width(10.dp))

        // 输入框
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 15.sp,
                color = TextGray
            ),
            cursorBrush = SolidColor(WarmOrange),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { onSearch(value) }
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = hint,
                            fontSize = 15.sp,
                            color = HintGray
                        )
                    }
                    innerTextField()
                }
            }
        )

        // 清除按钮
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "清除",
                    modifier = Modifier.size(18.dp),
                    tint = HintGray
                )
            }
        }
    }
}
