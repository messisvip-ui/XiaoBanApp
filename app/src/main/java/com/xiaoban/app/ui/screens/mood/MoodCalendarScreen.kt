package com.xiaoban.app.ui.screens.mood

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.ui.components.MoodSelector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * 心情日历页面 MVP。
 */
@Composable
fun MoodCalendarScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit = onBack,
    showBackButton: Boolean = true,
    modifier: Modifier = Modifier,
    viewModel: MoodViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(uiState.message, uiState.error) {
        val text = uiState.message ?: uiState.error
        if (text != null) {
            viewModel.clearNotice()
            snackbarHostState.showSnackbar(text)
        }
    }

    LaunchedEffect(uiState.saveCompletedCount) {
        if (uiState.saveCompletedCount > 0 && !uiState.showPoemDialog && !uiState.isGeneratingPoem) {
            viewModel.consumeSaveCompleted()
            onSaved()
        }
    }


    // ---- AI poem dialog ----
    var showPoemDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.showPoemDialog) {
        if (uiState.showPoemDialog) {
            showPoemDialog = true
        }
    }

    if (showPoemDialog) {
        AlertDialog(
            onDismissRequest = { showPoemDialog = false; viewModel.dismissPoem() },
            title = { Text(if (uiState.isGeneratingPoem) "正在为你寻一句诗..." else uiState.poemText?.let { "知音相赠" } ?: "记录成功") },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (uiState.isGeneratingPoem) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("正在为你寻一句诗...", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        uiState.poemText?.let { poem ->
                            Text(text = "「" + poem + "」", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, fontStyle = FontStyle.Italic)
                            Spacer(Modifier.height(8.dp))
                            uiState.empathyText?.let { emp ->
                                Text(text = emp, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } ?: Text("心情已保存❤️", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPoemDialog = false; viewModel.dismissPoem() }) {
                    Text(if (uiState.poemText != null) "收藏" else "好的")
                }
            },
            dismissButton = if (uiState.poemText != null) { { TextButton(onClick = { showPoemDialog = false; viewModel.dismissPoem() }) { Text("返回") } } } else null
        )
    }


    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MoodTopBar(
                onBack = onBack,
                showBackButton = showBackButton
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            MonthHeader(
                title = uiState.monthTitle,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth
            )

            CalendarGrid(
                days = uiState.days,
                selectedDate = uiState.selectedDate,
                onSelectDate = viewModel::selectDate
            )

            MoodEditor(
                selectedDate = uiState.selectedDate,
                selectedMoodIndex = uiState.selectedMoodIndex,
                note = uiState.note,
                poemText = uiState.poemText,
                empathyText = uiState.empathyText,
                isSaving = uiState.isSaving,
                onMoodSelected = viewModel::selectMood,
                onNoteChange = viewModel::updateNote,
                onSave = {
                    keyboardController?.hide()
                    focusManager.clearFocus(force = true)
                    viewModel.saveMood()
                }
            )
        }
    }
}

@Composable
private fun MoodTopBar(
    onBack: () -> Unit,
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
                Text(
                    text = "心情日历",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun MonthHeader(
    title: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun CalendarGrid(
    days: List<MoodViewModel.CalendarDayInfo>,
    selectedDate: String,
    onSelectDate: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            days.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        CalendarDayCell(
                            day = day,
                            selected = day.date == selectedDate,
                            onClick = { onSelectDate(day.date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: MoodViewModel.CalendarDayInfo,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val markerColor = moodColor(day.moodLabel)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = when {
                    selected -> MaterialTheme.colorScheme.primaryContainer
                    day.isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (day.inCurrentMonth) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(markerColor ?: Color.Transparent)
            )
        }
    }
}

@Composable
private fun MoodEditor(
    selectedDate: String,
    selectedMoodIndex: Int,
    note: String,
    poemText: String?,
    empathyText: String?,
    isSaving: Boolean,
    onMoodSelected: (Int, com.xiaoban.app.ui.components.MoodOption) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = selectedDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            MoodSelector(
                selectedIndex = selectedMoodIndex,
                onMoodSelected = onMoodSelected
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("今天想记下什么") },
                placeholder = { Text("一句话也可以") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp)
            )

            if (!poemText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "已收藏的诗句",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "「$poemText」",
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!empathyText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = empathyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onSave,
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isSaving) "保存中..." else "保存心情")
            }
        }
    }
}

private fun moodColor(label: String?): Color? = when (label) {
    "happy" -> Color(0xFFF5A623)
    "calm" -> Color(0xFF7BC67E)
    "tired" -> Color(0xFFB0A0C0)
    "sad" -> Color(0xFF89BDE0)
    "angry" -> Color(0xFFE08080)
    else -> null
}
