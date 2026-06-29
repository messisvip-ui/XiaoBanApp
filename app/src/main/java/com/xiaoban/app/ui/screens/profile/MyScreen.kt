package com.xiaoban.app.ui.screens.profile

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * “我的”页 MVP。
 */
@Composable
fun MyScreen(
    onOpenAiSettings: () -> Unit,
    onOpenThemePicker: () -> Unit = {},
    onOpenReminderSettings: () -> Unit,
    onOpenDataManage: () -> Unit,
    onOpenPetManage: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenGrowthWall: () -> Unit = {},
    onOpenAchievement: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val profile by profileViewModel.profile.collectAsState()
    val displayName = remember(profile?.name) { teacherDisplayName(profile?.name) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ProfileHeader(displayName = displayName)

        SettingsGroup(
            title = "常用设置",
            items = listOf(
                MyMenuItem(
                    title = "主题配色",
                    description = "选择让你放松的界面配色方案",
                    icon = Icons.Default.Palette,
                    onClick = onOpenThemePicker
                ),
                MyMenuItem(
                    title = "AI 设置",
                    description = "API Key、模型名和接口地址",
                    icon = Icons.Default.Psychology,
                    onClick = onOpenAiSettings
                ),
                MyMenuItem(
                    title = "提醒设置",
                    description = "查看宠物关怀提醒状态",
                    icon = Icons.Default.Notifications,
                    onClick = onOpenReminderSettings
                ),
                MyMenuItem(
                    title = "数据管理",
                    description = "本地数据说明、导出和清理入口",
                    icon = Icons.Default.DataObject,
                    onClick = onOpenDataManage
                )
            )
        )

        SettingsGroup(
            title = "宠物与账户",
            items = listOf(
                MyMenuItem(
                    title = "宠物管理",
                    description = "查看宠物详情、更换小伙伴",
                    icon = Icons.Default.Person,
                    enabled = true,
                    onClick = onOpenPetManage
                ),
                MyMenuItem(
                    title = "成长墙",
                    description = "查看宠物成长历程和成就里程碑",
                    icon = Icons.Default.Person,
                    enabled = true,
                    onClick = onOpenGrowthWall
                ),
                MyMenuItem(
                    title = "成就殿堂",
                    description = "查看已解锁和未解锁的全部成就",
                    icon = Icons.Default.EmojiEvents,
                    enabled = true,
                    onClick = onOpenAchievement
                ),
                MyMenuItem(
                    title = "个人资料",
                    description = "姓名、学科、年级和沟通偏好",
                    icon = Icons.Default.Settings,
                    enabled = true,
                    onClick = onOpenProfile
                )
            )
        )
    }
}

@Composable
private fun ProfileHeader(displayName: String) {
    val context = LocalContext.current
    val dailyPhrase = remember { DailyEncouragement.getTodaysPhrase(context) }
    val avatarText = remember(displayName) { displayName.firstOrNull()?.toString() ?: "师" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = dailyPhrase,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "小伴也这样觉得", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

private fun teacherDisplayName(name: String?): String {
    val trimmed = name.orEmpty().trim()
    if (trimmed.isBlank() || trimmed == "老师") return "老师"
    return if (trimmed.endsWith("老师") || trimmed.endsWith("主任")) {
        trimmed
    } else {
        "${trimmed.first()}老师"
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    items: List<MyMenuItem>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsRow(item = item)
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(item: MyMenuItem) {
    val contentColor = if (item.enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.enabled && item.onClick != null) {
                item.onClick?.invoke()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (item.enabled) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "进入",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class MyMenuItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val enabled: Boolean = true,
    val onClick: (() -> Unit)? = null
)

// =========================================================================
// 每日鼓励语池
// =========================================================================
private object DailyEncouragement {
    private const val PREFS_KEY = "daily_encouragement"
    private const val DATE_KEY = "daily_encouragement_date"

    private val localPool = listOf(
        "愿今天也给自己留一点温柔",
        "你已经做得很好了，休息一下吧",
        "每天都是一次新的开始",
        "你的付出，总有人看得见",
        "累了就歇一歇，花儿不需要一直开",
        "照顾好自己，也是对学生负责",
        "今天也要记得喝水哦",
        "你值得被温柔以待",
        "慢慢来，不着急",
        "深呼吸，一切都会好起来的",
        "你是教室里最温暖的那束光",
        "别忘了，你也是需要被照顾的人",
        "每一次疲惫都是成长的印记",
        "对自己说一句：辛苦了",
        "明天的你会感谢今天坚持的自己",
        "给自己泡杯茶，静一静",
        "你的微笑能照亮整个教室",
        "真正的强大，是允许自己脆弱",
        "做个好梦，明天继续发光",
        "你的耐心正在悄悄改变某个孩子的一生",
        "累了就对自己说：没关系",
        "每天给自己三分钟安静",
        "你是独一无二的存在",
        "别太苛责自己，你已经足够好",
        "愿你在忙碌中仍能听见自己的心跳",
        "善待自己，就像你善待每一个孩子",
        "有时候，停下来也是一种前进",
        "你的温柔是这个世界最需要的东西",
        "相信自己，你比想象中更坚强",
        "今天，把掌声也留给自己",
        "春风吹过的时候，记得你也曾是少年",
        "心里的花，也需要阳光和雨露",
        "每一次跌倒，都是大地在拥抱你",
        "你眼里的星光，从未熄灭过",
        "放慢脚步，让灵魂跟上来",
        "不必完美，真实就够了",
        "偶尔停下，是为了更好地出发",
        "你的故事里，藏着很多孩子的未来",
        "记得给自己一个拥抱",
        "万物皆有裂痕，那是光照进来的地方",
        "天色尚早，前路且长",
        "你种下的种子，终会开花",
        "你就是自己生命的诗人",
        "愿你的每一天都有不期而遇的温暖",
        "小小的坚持，是伟大的开始",
        "别忘了，你也是某人的星辰大海",
        "喘口气，世界不会因此停下来",
        "你给出去的爱，终会回到你身上",
        "山水有相逢，温暖有回响",
        "桃李不言，下自成蹊"
    )

    fun getTodaysPhrase(context: Context): String {
        val prefs = context.getSharedPreferences("xiaoban_prefs", Context.MODE_PRIVATE)
        val today = java.time.LocalDate.now().toString()

        // 如果当天已经有AI生成的，优先用
        val cachedDate = prefs.getString(DATE_KEY, "")
        val cachedPhrase = prefs.getString(PREFS_KEY, "")
        if (cachedDate == today && !cachedPhrase.isNullOrBlank()) {
            return cachedPhrase
        }

        // 用本地池轮换
        val index = (java.time.LocalDate.now().dayOfYear * 7) % localPool.size
        return localPool[index]
    }

    /**
     * 保存 AI 生成的鼓励语（由外部调用，比如在 App 启动时异步生成）
     */
    fun cacheAiPhrase(context: Context, phrase: String) {
        val prefs = context.getSharedPreferences("xiaoban_prefs", Context.MODE_PRIVATE)
        val today = java.time.LocalDate.now().toString()
        prefs.edit()
            .putString(DATE_KEY, today)
            .putString(PREFS_KEY, phrase)
            .apply()
    }
}
