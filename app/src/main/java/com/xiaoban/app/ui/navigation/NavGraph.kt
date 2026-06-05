package com.xiaoban.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.xiaoban.app.ui.screens.chat.ChatScreen
import com.xiaoban.app.ui.screens.main.MainScreen
import com.xiaoban.app.ui.screens.mood.MoodCalendarScreen
import com.xiaoban.app.ui.screens.pet.PetHomeScreen
import com.xiaoban.app.ui.screens.settings.AISettingsScreen
import com.xiaoban.app.ui.screens.settings.DataManageScreen
import com.xiaoban.app.ui.screens.settings.ReminderSettingsScreen

/**
 * 应用全局导航图
 *
 * 基于 Navigation Compose 实现的完整路由注册与页面切换。
 * 包含以下功能：
 * - 注册所有页面路由和参数
 * - 处理路径参数传递（conversationId、accessoryId）
 * - 支持 Deep Link（从通知点击跳转到特定页面）
 * - 页面切换过渡动画（滑动 + 淡入淡出）
 *
 * @param navController Navigation 控制器，管理页面栈
 * @param startDestination 起始页面路由，默认为 Splash
 */
@Composable
fun XiaoBanNavGraph(
    navController: NavHostController,
    startDestination: String = Route.Splash.path
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        // 全局默认过渡动画：水平滑动
        enterTransition = { defaultEnterTransition() },
        exitTransition = { defaultExitTransition() },
        popEnterTransition = { defaultPopEnterTransition() },
        popExitTransition = { defaultPopExitTransition() }
    ) {
        // =====================================================================
        // 启动与引导页
        // =====================================================================

        /** 启动页（闪屏页） */
        composable(
            route = Route.Splash.path,
            // 启动页使用淡入动画，无滑动
            enterTransition = { fadeIn(animationSpec = tween(800)) },
            exitTransition = { fadeOut(animationSpec = tween(400)) }
        ) {
            // 简单闪屏：显示 App 名，800ms 后自动跳转到宠物主页
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "小伴",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LaunchedEffect(Unit) {
                delay(800)
                navController.navigate(Route.Main.path) {
                    popUpTo(Route.Splash.path) { inclusive = true }
                }
            }
        }

        /** 首次使用引导页 */
        composable(
            route = Route.Onboarding.path,
            enterTransition = { fadeIn(animationSpec = tween(600)) },
            exitTransition = { fadeOut(animationSpec = tween(400)) }
        ) {
            // TODO: 替换为实际的 OnboardingScreen 组件
            // OnboardingScreen(navController = navController)
        }

        /** 主界面容器（含底部导航栏） */
        composable(
            route = Route.Main.path,
            enterTransition = { fadeIn(animationSpec = tween(400)) },
            exitTransition = { fadeOut(animationSpec = tween(400)) }
        ) {
            MainScreen(
                onOpenAiSettings = {
                    navController.navigate(Route.AISettings.path)
                },
                onOpenReminderSettings = {
                    navController.navigate(Route.ReminderSettings.path)
                },
                onOpenDataManage = {
                    navController.navigate(Route.DataManage.path)
                }
            )
        }

        // =====================================================================
        // 家园 Tab —— 宠物互动与装扮
        // =====================================================================

        /** 宠物主页 */
        composable(route = Route.PetHome.path) {
            PetHomeScreen(
                onOpenChat = {
                    navController.navigate(Route.Chat.createRoute("default_conversation"))
                },
                onOpenMood = {
                    navController.navigate(Route.MoodCalendar.path)
                }
            )
        }

        /** 成长墙 */
        composable(route = Route.GrowthWall.path) {
            // TODO: GrowthWallScreen(navController = navController)
        }

        /** 装扮商店 */
        composable(route = Route.Shop.path) {
            // TODO: ShopScreen(navController = navController)
        }

        /** 配饰详情页（带 accessoryId 参数） */
        composable(
            route = Route.AccessoryDetail.path,
            arguments = listOf(
                navArgument(Route.AccessoryDetail.ARG_ACCESSORY_ID) {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) { backStackEntry ->
            // 从路径参数中获取配饰 ID
            val accessoryId = backStackEntry.arguments
                ?.getString(Route.AccessoryDetail.ARG_ACCESSORY_ID)
                .orEmpty()
            // TODO: AccessoryDetailScreen(accessoryId = accessoryId, navController = navController)
        }

        // =====================================================================
        // 树洞 Tab —— AI 对话与倾诉
        // =====================================================================

        /** 会话列表页 */
        composable(
            route = Route.ChatList.path,
            // 支持从通知 Deep Link 直接跳转到会话列表
            deepLinks = listOf(
                navDeepLink { uriPattern = "xiaoban://chat_list" }
            )
        ) {
            ChatScreen(
                conversationId = "default_conversation",
                onBack = {
                    navController.navigate(Route.PetHome.path) {
                        popUpTo(Route.PetHome.path) { inclusive = true }
                    }
                },
                onOpenSettings = {
                    navController.navigate(Route.AISettings.path)
                },
                showBackButton = true
            )
        }

        /** 对话页面（带 conversationId 参数） */
        composable(
            route = Route.Chat.path,
            arguments = listOf(
                navArgument(Route.Chat.ARG_CONVERSATION_ID) {
                    type = NavType.StringType
                    nullable = false
                }
            ),
            // 支持从通知 Deep Link 直接跳转到特定对话
            deepLinks = listOf(
                navDeepLink { uriPattern = "xiaoban://chat/{conversationId}" }
            )
        ) { backStackEntry ->
            // 从路径参数中获取会话 ID
            val conversationId = backStackEntry.arguments
                ?.getString(Route.Chat.ARG_CONVERSATION_ID)
                .orEmpty()
            ChatScreen(
                conversationId = conversationId,
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.PetHome.path)
                    }
                },
                onOpenSettings = {
                    navController.navigate(Route.AISettings.path)
                },
                showBackButton = true
            )
        }

        /** 对话设置页（带 conversationId 参数） */
        composable(
            route = Route.ChatSettings.path,
            arguments = listOf(
                navArgument(Route.ChatSettings.ARG_CONVERSATION_ID) {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments
                ?.getString(Route.ChatSettings.ARG_CONVERSATION_ID)
                .orEmpty()
            // TODO: ChatSettingsScreen(conversationId = conversationId, navController = navController)
        }

        // =====================================================================
        // 心情 Tab —— 情绪记录与分析
        // =====================================================================

        /** 心情日历页 */
        composable(
            route = Route.MoodCalendar.path,
            // 支持从通知 Deep Link 跳转到心情日历
            deepLinks = listOf(
                navDeepLink { uriPattern = "xiaoban://mood_calendar" }
            )
        ) {
            MoodCalendarScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.PetHome.path)
                    }
                },
                onSaved = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.Main.path)
                    }
                },
                showBackButton = true
            )
        }

        /** 心情趋势页 */
        composable(route = Route.MoodTrend.path) {
            // TODO: MoodTrendScreen(navController = navController)
        }

        /** 心情记录页（新建/编辑） */
        composable(route = Route.MoodRecord.path) {
            // TODO: MoodRecordScreen(navController = navController)
        }

        // =====================================================================
        // 我的 Tab —— 个人设置与管理
        // =====================================================================

        /** 个人资料页 */
        composable(route = Route.Profile.path) {
            // TODO: ProfileScreen(navController = navController)
        }

        /** 宠物管理页 */
        composable(route = Route.PetManage.path) {
            // TODO: PetManageScreen(navController = navController)
        }

        /** 提醒设置页 */
        composable(route = Route.ReminderSettings.path) {
            ReminderSettingsScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.Main.path)
                    }
                }
            )
        }

        /** AI 设置页 */
        composable(route = Route.AISettings.path) {
            AISettingsScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.PetHome.path)
                    }
                },
                onSaved = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.Main.path)
                    }
                }
            )
        }

        /** 记忆管理页 */
        composable(route = Route.MemoryManage.path) {
            // TODO: MemoryManageScreen(navController = navController)
        }

        /** 数据管理页 */
        composable(route = Route.DataManage.path) {
            DataManageScreen(
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Route.Main.path)
                    }
                }
            )
        }
    }
}

// =============================================================================
// 页面过渡动画定义
// =============================================================================

/** 动画持续时间（毫秒） */
private const val ANIMATION_DURATION = 350

/**
 * 默认进入动画：从右侧滑入 + 淡入
 *
 * 模拟 Android 标准的页面推入效果，新页面从右向左滑入。
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.defaultEnterTransition() =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeIn(animationSpec = tween(ANIMATION_DURATION))

/**
 * 默认退出动画：向左滑出 + 淡出
 *
 * 当前页面向左滑出，为新页面让出空间。
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.defaultExitTransition() =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> -fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeOut(animationSpec = tween(ANIMATION_DURATION))

/**
 * 默认返回进入动画：从左侧滑入 + 淡入
 *
 * 返回操作时，底层页面从左侧滑回。
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.defaultPopEnterTransition() =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> -fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeIn(animationSpec = tween(ANIMATION_DURATION))

/**
 * 默认返回退出动画：向右滑出 + 淡出
 *
 * 返回操作时，当前页面向右滑出。
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.defaultPopExitTransition() =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> fullWidth / 3 },
        animationSpec = tween(ANIMATION_DURATION)
    ) + fadeOut(animationSpec = tween(ANIMATION_DURATION))
