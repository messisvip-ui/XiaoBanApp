package com.xiaoban.app.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.domain.model.KeyMemoryInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryManageScreen(
    onBack: () -> Unit
) {
    val viewModel: MemoryManageViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Manager") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.clearAll() }) { Text("Clear All") }
                }
            )
        }
    ) { pd ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(pd), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.memories.isEmpty() -> Box(Modifier.fillMaxSize().padding(pd), contentAlignment = Alignment.Center) {
                Text("No memories yet", style = MaterialTheme.typography.bodyLarge)
            }
            else -> LazyColumn(Modifier.padding(pd)) {
                items(state.memories, key = { it.memoryId }) { memory ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(memory.category, fontWeight = FontWeight.Bold)
                                Text(memory.content, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { viewModel.deleteMemory(memory.memoryId) }) {
                                Icon(Icons.Filled.Delete, "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}