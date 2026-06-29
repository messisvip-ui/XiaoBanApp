package com.xiaoban.app.ui.screens.chat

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.data.local.dao.ConversationSummary
import com.xiaoban.app.ui.theme.CardWhite
import com.xiaoban.app.ui.theme.CreamWhite
import com.xiaoban.app.ui.theme.DarkBrown
import com.xiaoban.app.ui.theme.DividerColor
import com.xiaoban.app.ui.theme.HintBrown
import com.xiaoban.app.ui.theme.LightBrown
import com.xiaoban.app.ui.theme.MediumBrown
import com.xiaoban.app.ui.theme.WarmOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onBack: () -> Unit,
    onConversationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    onNewConversation: () -> Unit = {},
    viewModel: ChatListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }

    // 每次进入页面时刷新列表
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "树洞对话",
                        fontWeight = FontWeight.SemiBold,
                        color = DarkBrown
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回",
                                tint = DarkBrown
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNewConversation) {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "开始新对话",
                            tint = DarkBrown
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamWhite
                )
            )
        },
        containerColor = CreamWhite
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = WarmOrange)
            }
        } else if (state.conversations.isEmpty()) {
            EmptyConversationList(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                onNewConversation = onNewConversation
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(
                    items = state.conversations,
                    key = { it.conversation_id }
                ) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        onClick = { onConversationClick(conversation.conversation_id) },
                        onDelete = { showDeleteDialog = conversation.conversation_id }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // 删除确认弹窗
        showDeleteDialog?.let { convId ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("删除对话", fontWeight = FontWeight.SemiBold) },
                text = { Text("确定删除这条对话记录吗？删除后不可恢复。") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteConversation(convId)
                        showDeleteDialog = null
                    }) {
                        Text("删除", color = WarmOrange)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("取消", color = MediumBrown)
                    }
                }
            )
        }
    }
}

@Composable
private fun ConversationItem(
    conversation: ConversationSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(CardWhite)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = conversation.first_user_msg ?: "新对话",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = DarkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = formatTime(conversation.last_time),
                style = MaterialTheme.typography.bodySmall,
                color = HintBrown
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "共 ${conversation.msg_count} 条消息",
                style = MaterialTheme.typography.bodySmall,
                color = LightBrown
            )

            IconButton(
                onClick = onDelete,
                modifier = Modifier.height(32.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除对话",
                    tint = LightBrown,
                    modifier = Modifier.height(18.dp)
                )
            }
        }

        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
    }
}

@Composable
private fun EmptyConversationList(
    modifier: Modifier = Modifier,
    onNewConversation: () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Chat,
                contentDescription = null,
                tint = HintBrown,
                modifier = Modifier.height(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "还没有对话记录",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = LightBrown
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "去和你的宠物伙伴聊聊吧",
                fontSize = 14.sp,
                color = HintBrown
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(onClick = onNewConversation) {
                Text("开始新对话")
            }
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "刚刚"
        diff < 3600_000 -> "${diff / 60_000} 分钟前"
        diff < 86400_000 -> "${diff / 3600_000} 小时前"
        diff < 604800_000 -> "${diff / 86400_000} 天前"
        else -> {
            val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}
