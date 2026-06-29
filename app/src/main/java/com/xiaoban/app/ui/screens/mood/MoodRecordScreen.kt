package com.xiaoban.app.ui.screens.mood

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodRecordScreen(
    onBack: () -> Unit
) {
    val viewModel: MoodRecordViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    var showPoemDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.saved, state.isGeneratingPoem) {
        if (state.saved && !state.isGeneratingPoem) {
            showPoemDialog = true
        }
    }

    // ---- AI poem generation dialog ----
    if (showPoemDialog && state.saved) {
        AlertDialog(
            onDismissRequest = { showPoemDialog = false; onBack() },
            title = {
                Text(
                    if (state.isGeneratingPoem) "正在为你寻一句诗..."
                    else state.poemText?.let { "知音相赠" } ?: "记录成功"
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (state.isGeneratingPoem) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "小伴正在翻阅诗词，\n为你寻一句知心话...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (state.poemText != null) {
                        Text(
                            text = "「${state.poemText}」",
                            style = MaterialTheme.typography.titleMedium,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        )
                        if (state.empathyText != null) {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = state.empathyText!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text("心情已记录，愿每一天都被温柔以待")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showPoemDialog = false
                    viewModel.dismissPoem()
                    onBack()
                }) {
                    Text(if (state.poemText != null) "收藏" else "好的")
                }
            },
            dismissButton = if (state.poemText != null) {
                {
                    TextButton(onClick = {
                        showPoemDialog = false
                        viewModel.dismissPoem()
                        onBack()
                    }) {
                        Text("返回")
                    }
                }
            } else null
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Mood") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pd ->
        Column(Modifier.padding(pd).imePadding().padding(16.dp)) {
            Text("How are you feeling?", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("happy" to ":)","calm" to ":|","tired" to "-_-","anxious" to "o_o","sad" to ":(","angry" to ">_<").forEach { (mood, emoji) ->
                    FilterChip(
                        selected = state.selectedMood == mood,
                        onClick = { viewModel.selectMood(mood) },
                        label = { Text(emoji) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.note,
                onValueChange = { viewModel.updateNote(it) },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth().height(100.dp)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    viewModel.save()
                },
                enabled = !state.isSaving && !state.isGeneratingPoem,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.isSaving) "Saving..." else "Save") }
            if (state.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
