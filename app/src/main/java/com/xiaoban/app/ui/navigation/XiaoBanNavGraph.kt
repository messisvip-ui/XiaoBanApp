package com.xiaoban.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * 小伴 App 导航图
 *
 * 底部导航栏包含 4 个 Tab：
 * - 家园（宠物主页）
 * - 树洞（AI 对话）
 * - 心情（心情记录）
 * - 我的（个人设置）
 */

/**
 * 底部导航栏 Tab 定义
 */
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val iconRes: Int? = null  // TODO: 替换为实际图标资源
) {
    data object Home : BottomNavItem("home", "家园")
    data object TreeHole : BottomNavItem("tree_hole", "树洞")
    data object Mood : BottomNavItem("mood", "心情")
    data object Profile : BottomNavItem("profile", "我的")

    companion object {
        val items = listOf(Home, TreeHole, Mood, Profile)
    }
}

/**
 * 主导航图 Composable
 *
 * 包含 Scaffold + BottomNavigationBar + NavHost
 */
@Composable
fun XiaoBanNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                BottomNavItem.items.forEach { item ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                // 避免重复创建相同的目的地
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // 点击已选中的 tab 不创建新实例
                                launchSingleTop = true
                                // 恢复之前保存的状态
                                restoreState = true
                            }
                        },
                        icon = {
                            // TODO: 替换为实际图标，目前使用文字占位
                            Text(item.label.first().toString())
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route) {
                // TODO: Phase B 实现宠物主页
                PlaceholderScreen("家园 - 宠物主页")
            }
            composable(BottomNavItem.TreeHole.route) {
                // TODO: Phase B 实现树洞 AI 对话
                PlaceholderScreen("树洞 - AI 对话")
            }
            composable(BottomNavItem.Mood.route) {
                // TODO: Phase B 实现心情记录
                PlaceholderScreen("心情 - 心情记录")
            }
            composable(BottomNavItem.Profile.route) {
                // TODO: Phase B 实现个人设置
                PlaceholderScreen("我的 - 个人设置")
            }
        }
    }
}

/**
 * 占位页面 Composable，Phase B 开发时替换为实际页面
 */
@Composable
private fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}
