package com.xiaoban.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部导航栏 Tab 项定义
 *
 * App 底部导航包含四个主 Tab，每个 Tab 对应一个功能分区。
 * 提供选中/未选中两种图标，以及标签文字和对应的根路由。
 *
 * @property route 该 Tab 对应的根页面路由（点击后导航到此页面）
 * @property label Tab 显示的文字标签
 * @property selectedIcon 选中状态下的图标（实心/填充风格）
 * @property unselectedIcon 未选中状态下的图标（描边/轮廓风格）
 */
data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    companion object {
        /**
         * 获取底部导航栏所有 Tab 项的列表
         *
         * 顺序即为底部导航栏从左到右的显示顺序：
         * 1. 家园 —— 宠物互动与装扮
         * 2. 树洞 —— AI 对话与倾诉
         * 3. 心情 —— 情绪记录与分析
         * 4. 我的 —— 个人设置与管理
         *
         * @return 四个 BottomNavItem 组成的列表
         */
        fun items(): List<BottomNavItem> = listOf(
            // Tab 1: 家园 —— 宠物主页入口
            BottomNavItem(
                route = Route.PetHome.path,
                label = "家园",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),

            // Tab 2: 树洞 —— AI 对话列表入口
            BottomNavItem(
                route = Route.ChatList.path,
                label = "树洞",
                selectedIcon = Icons.Filled.Chat,
                unselectedIcon = Icons.Outlined.ChatBubbleOutline
            ),

            // Tab 3: 心情 —— 心情日历入口
            BottomNavItem(
                route = Route.MoodCalendar.path,
                label = "心情",
                selectedIcon = Icons.Filled.EmojiEmotions,
                unselectedIcon = Icons.Outlined.EmojiEmotions
            ),

            // Tab 4: 我的 —— 个人中心入口
            BottomNavItem(
                route = Route.Profile.path,
                label = "我的",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.PersonOutline
            )
        )
    }
}
