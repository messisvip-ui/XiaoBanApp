package com.xiaoban.app.ui.navigation

/**
 * 应用全局路由定义
 *
 * 使用 sealed class 保证路由的类型安全和编译期检查。
 * 每个页面路由对应一个 object 或带参数的 class。
 * 带路径参数的路由提供 createRoute() 方法用于动态构建完整路由。
 *
 * 页面分组对应 App 底部导航的四个 Tab：
 * - 家园（PetHome、GrowthWall、Shop、AccessoryDetail）
 * - 树洞（ChatList、Chat、ChatSettings）
 * - 心情（MoodCalendar、MoodTrend、MoodRecord）
 * - 我的（Profile、PetManage、ReminderSettings、AISettings、MemoryManage、DataManage）
 */
sealed class Route(val path: String) {

    // =========================================================================
    // 启动与引导页
    // =========================================================================

    /** 启动页（闪屏页），展示品牌 Logo 和加载动画 */
    data object Splash : Route("splash")

    /** 首次使用引导页，介绍 App 功能并引导用户完成初始设置 */
    data object Onboarding : Route("onboarding")

    /** MBTI人格测试页，通过12题测试推荐宠物和对话风格 */
    data object MbtiTest : Route("mbti_test")

    /** 主界面容器（包含底部导航栏和四个 Tab） */
    data object Main : Route("main")

    // =========================================================================
    // 家园 Tab —— 宠物互动与装扮
    // =========================================================================

    /** 宠物主页，展示宠物状态和互动区域 */
    data object PetHome : Route("pet_home")

    /** 成长墙，记录用户与宠物的成长里程碑 */
    data object GrowthWall : Route("growth_wall")

    /** 装扮商店，浏览和购买宠物配饰 */
    data object Shop : Route("shop")

    /** 配饰详情页，展示单个配饰的详细信息和购买选项 */
    data object AccessoryDetail : Route("accessory_detail/{accessoryId}") {
        /** 路径参数名：配饰 ID */
        const val ARG_ACCESSORY_ID = "accessoryId"

        /**
         * 构建带配饰 ID 参数的完整路由
         *
         * @param accessoryId 配饰的唯一标识符
         * @return 完整的路由路径字符串
         */
        fun createRoute(accessoryId: String): String =
            "accessory_detail/$accessoryId"
    }

    // =========================================================================
    // 树洞 Tab —— AI 对话与倾诉
    // =========================================================================

    /** 会话列表页，展示所有历史对话 */
    data object ChatList : Route("chat_list")

    /** 对话页面，与 AI 进行一对一对话（带路径参数） */
    data object Chat : Route("chat/{conversationId}") {
        /** 路径参数名：会话 ID */
        const val ARG_CONVERSATION_ID = "conversationId"

        /**
         * 构建带会话 ID 参数的完整路由
         *
         * @param conversationId 会话的唯一标识符
         * @return 完整的路由路径字符串
         */
        fun createRoute(conversationId: String): String =
            "chat/$conversationId"
    }

    /** 对话设置页，配置单个对话的 AI 参数（温度、人格等） */
    data object ChatSettings : Route("chat_settings/{conversationId}") {
        /** 路径参数名：会话 ID */
        const val ARG_CONVERSATION_ID = "conversationId"

        /**
         * 构建带会话 ID 参数的完整路由
         *
         * @param conversationId 会话的唯一标识符
         * @return 完整的路由路径字符串
         */
        fun createRoute(conversationId: String): String =
            "chat_settings/$conversationId"
    }

    // =========================================================================
    // 心情 Tab —— 情绪记录与分析
    // =========================================================================

    /** 心情日历页，以日历视图展示每日心情记录 */
    data object MoodCalendar : Route("mood_calendar")

    /** 心情趋势页，以图表展示心情变化趋势 */
    data object MoodTrend : Route("mood_trend")

    /** 心情记录页，新建或编辑一条心情记录 */
    data object MoodRecord : Route("mood_record")

    // =========================================================================
    // 我的 Tab —— 个人设置与管理
    // =========================================================================

    /** 个人资料页，展示用户基本信息和统计数据 */
    data object Profile : Route("profile")

    /** 宠物管理页，切换/更换宠物形象 */
    data object PetManage : Route("pet_manage")

    /** 提醒设置页，配置每日签到提醒和关怀推送时间 */
    data object ReminderSettings : Route("reminder_settings")

    /** AI 设置页，配置大模型 API 地址、Key、模型选择等 */
    data object AISettings : Route("ai_settings")

    /** 记忆管理页，查看和管理 AI 提取的长期记忆 */
    data object MemoryManage : Route("memory_manage")

    /** 数据管理页，导出数据、清除缓存、备份与恢复 */
    data object DataManage : Route("data_manage")

    /** 成就殿堂页，展示已解锁和未解锁的全部成就 */
    data object Achievement : Route("achievement")

    data object ThemePicker : Route("theme_picker")
}
