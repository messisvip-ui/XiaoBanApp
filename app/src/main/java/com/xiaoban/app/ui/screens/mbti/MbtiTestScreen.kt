package com.xiaoban.app.ui.screens.mbti

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.domain.model.PetCompatibilityProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbtiTestScreen(
    viewModel: MbtiTestViewModel = hiltViewModel(),
    onComplete: (compatibilityProfile: PetCompatibilityProfile) -> Unit,
    onManualSelect: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.compatibilityProfile) {
        val profile = uiState.compatibilityProfile ?: return@LaunchedEffect
        Toast.makeText(context, "你的MBTI类型: ${uiState.mbtiType} - ${profile.speciesChinese}", Toast.LENGTH_LONG).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MBTI人格测试") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!uiState.isTesting) {
                MbtiResultContent(
                    state = uiState,
                    onAccept = { uiState.compatibilityProfile?.let(onComplete) },
                    onManual = onManualSelect
                )
            } else {
                MbtiQuestionContent(uiState) { optionA -> viewModel.selectOption(optionA) }
            }
        }
    }
}

@Composable
private fun MbtiQuestionContent(state: MbtiUiState, onSelect: (Boolean) -> Unit) {
    val q = state.questions.getOrNull(state.currentQuestionIndex) ?: return
    Text("${state.currentQuestionIndex + 1} / ${state.questions.size}",
        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(4.dp))
    LinearProgressIndicator(
        progress = { (state.currentQuestionIndex + 1f) / state.questions.size },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(24.dp))
    Text(q.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Spacer(Modifier.height(32.dp))
    OptionButton("A", q.optionA, Modifier.fillMaxWidth()) { onSelect(true) }
    Spacer(Modifier.height(12.dp))
    OptionButton("B", q.optionB, Modifier.fillMaxWidth()) { onSelect(false) }
}

@Composable
private fun MbtiResultContent(
    state: MbtiUiState,
    onAccept: () -> Unit,
    onManual: () -> Unit
) {
    val profile = state.compatibilityProfile ?: return

    // 向上滚动以展示完整结果
    val scrollState = rememberScrollState()
    Column(
        Modifier.verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // MBTI类型展示
        Text("你的MBTI类型", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(
            state.mbtiType ?: "",
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(profile.toneStyle, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(28.dp))

        // 推荐宠物卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "推荐宠物",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        profile.speciesChinese,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "命名${profile.recommendedName}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    profile.petPersonality,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // 匹配原因
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "为什么是${profile.speciesChinese}？",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    profile.matchReason,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 互补 + 共鸣
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TraitCard("互补特质", profile.complementaryTrait, Modifier.weight(1f))
            TraitCard("共鸣特质", profile.resonantTrait, Modifier.weight(1f))
        }

        Spacer(Modifier.height(32.dp))

        // 操作按钮
        Button(
            onClick = { onAccept() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text("就选${profile.recommendedName}了！", fontSize = 16.sp)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onManual,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text("我自己选", fontSize = 16.sp)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TraitCard(title: String, content: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                content,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OptionButton(
    label: String, text: String, modifier: Modifier, onClick: () -> Unit
) {
    Surface(
        modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) { Text(label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.width(12.dp))
            Text(text, modifier = Modifier.weight(1f), fontSize = 15.sp)
        }
    }
}