package com.xiaoban.app.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.ui.components.NoChatEmptyState
import com.xiaoban.app.ui.components.PetAvatar
import com.xiaoban.app.ui.components.PetBubble
import com.xiaoban.app.ui.components.TopicChipsSingleSelect
import com.xiaoban.app.ui.components.TypingIndicator
import com.xiaoban.app.ui.components.UserBubble
import com.xiaoban.app.ui.components.defaultTopics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 树洞 AI 对话页面。
 */
@Composable
fun ChatScreen(
    conversationId: String,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    showBackButton: Boolean = true,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var draft by remember { mutableStateOf("") }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(conversationId) {
        viewModel.openConversation(conversationId)
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAiSettingsStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.streamingText) {
        val extraStreamingItem = if (uiState.isStreaming) 1 else 0
        val lastIndex = uiState.messages.size + extraStreamingItem - 1
        if (lastIndex >= 0) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    fun sendCurrentDraft() {
        val content = draft.trim()
        if (content.isEmpty() || uiState.isStreaming) return
        draft = ""
        selectedTopicId = null
        viewModel.sendMessage(content)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ChatTopBar(
                petName = uiState.petName,
                petSpecies = uiState.petSpecies,
                onBack = onBack,
                onOpenSettings = onOpenSettings,
                showBackButton = showBackButton
            )
        },
        bottomBar = {
            Column {
                if (uiState.isStreaming) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = { viewModel.cancelStreaming() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("停止回复")
                        }
                    }
                }
                ChatInputBar(
                    value = draft,
                    onValueChange = { draft = it },
                    enabled = !uiState.isStreaming,
                    onSend = { sendCurrentDraft() }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (!uiState.hasApiKey) {
                MissingApiKeyBanner(onOpenSettings = onOpenSettings)
            }

            if (uiState.messages.isEmpty() && !uiState.isStreaming) {
                NoChatEmptyState(
                    modifier = Modifier.weight(1f),
                    onStartChat = {
                        draft = "今天有点累，想和你聊聊。"
                    }
                )

                TopicChipsSingleSelect(
                    topics = defaultTopics.take(8),
                    selectedTopicId = selectedTopicId,
                    onTopicSelected = { topic ->
                        selectedTopicId = topic.id
                        draft = "我想聊聊${topic.label}。"
                    },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    )
                ) {
                    items(
                        items = uiState.messages,
                        key = { message -> message.messageId }
                    ) { message ->
                        ChatMessageRow(
                            message = message,
                            petName = uiState.petName,
                            petSpecies = uiState.petSpecies,
                            onRetryMessage = { viewModel.retryLastMessage() }
                        )
                    }

                    if (uiState.isStreaming) {
                        item(key = "streaming") {
                            if (uiState.streamingText.isBlank()) {
                                TypingIndicator(
                                    petName = uiState.petName,
                                    petSpecies = uiState.petSpecies
                                )
                            } else {
                                PetBubble(
                                    message = uiState.streamingText,
                                    petName = uiState.petName,
                                    petSpecies = uiState.petSpecies
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingApiKeyBanner(
    onOpenSettings: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "还没有配置 API Key",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onOpenSettings) {
                Text("去设置")
            }
        }
    }
}

@Composable
private fun ChatTopBar(
    petName: String,
    petSpecies: String,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    showBackButton: Boolean
) {
    Surface(
        modifier = Modifier.statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }

                PetAvatar(
                    species = petSpecies,
                    name = petName,
                    modifier = Modifier.size(40.dp),
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = petName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "树洞",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "AI 设置"
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                    minLines = 1,
                    maxLines = 4,
                    placeholder = { Text("和小伙伴说点什么...") },
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() })
                )

                Spacer(modifier = Modifier.size(8.dp))

                IconButton(
                    onClick = onSend,
                    enabled = enabled && value.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled && value.isNotBlank()) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "发送",
                        tint = if (enabled && value.isNotBlank()) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageRow(
    onRetryMessage: () -> Unit = {},
    message: ChatMessageInfo,
    petName: String,
    petSpecies: String
) {
    val time = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(message.timestamp))
    }

    if (message.role == "user") {
        UserBubble(
            message = message.content,
            time = time
        )
    } else {
        PetBubble(
            message = message.content,
            petName = petName,
            petSpecies = petSpecies,
            time = time,
            isError = message.isError,
            onRetry = if (message.isError) onRetryMessage else null
        )
    }
}
