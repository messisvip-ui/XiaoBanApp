package com.xiaoban.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val XiaoBanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),    // 小标签、Chip
    small = RoundedCornerShape(12.dp),         // 输入框、小按钮
    medium = RoundedCornerShape(16.dp),        // 卡片、对话框
    large = RoundedCornerShape(20.dp),         // 大卡片、底部弹窗
    extraLarge = RoundedCornerShape(28.dp),    // 主按钮（打卡按钮）
)
