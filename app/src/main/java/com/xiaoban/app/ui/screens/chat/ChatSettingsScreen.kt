package com.xiaoban.app.ui.screens.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSettingsScreen(
    conversationId: String,
    onBack: () -> Unit
) {
    val viewModel: ChatSettingsViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(conversationId) { viewModel.loadInfo(conversationId) }

    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pd ->
        Column(Modifier.padding(pd).padding(16.dp)) {
            Text("Messages in this conversation: ${state.messageCount}")

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { viewModel.deleteConversation(conversationId) },
                enabled = !state.isDeleting,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isDeleting) "Deleting..." else "Delete Conversation")
            }

            if (state.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}