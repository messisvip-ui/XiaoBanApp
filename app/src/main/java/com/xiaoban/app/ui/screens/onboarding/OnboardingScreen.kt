package com.xiaoban.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.R
import com.xiaoban.app.ui.components.petDrawableRes

/**
 * 首次使用引导页
 *
 * 新用户在首次打开 App 时看到的引导流程。
 * 分为 3 步：欢迎 -> 选择宠物 -> 填写昵称。
 * 引导完成后调用 onComplete 回调。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    preSelectedSpecies: String? = null,
    preSelectedName: String? = null,
    onStartMbti: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val isProcessing by viewModel.isProcessing.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val totalSteps = 3
    var currentStep by remember { mutableIntStateOf(0) }
    var selectedSpecies by remember { mutableStateOf("cat") }
    var petName by remember { mutableStateOf("") }

    // 如果从 MBTI 测试返回了推荐物种，自动预选并跳转到选择步骤
    LaunchedEffect(preSelectedSpecies, preSelectedName) {
        if (preSelectedSpecies != null) {
            selectedSpecies = preSelectedSpecies
            if (!preSelectedName.isNullOrBlank()) {
                petName = preSelectedName
            }
            currentStep = 1 // 跳过欢迎页，直接到选择页
        }
    }

    // 宠物选项
    val petOptions = listOf(
        "cat" to "小橘猫",
        "dog" to "小柴犬",
        "rabbit" to "小兔子",
        "hamster" to "小仓鼠",
        "cactus" to "小仙人掌",
        "plant" to "小绿萝"
    )

    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar(it); viewModel.dismissError() }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // 进度指示器
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(totalSteps) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == currentStep) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (index <= currentStep)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                    if (index < totalSteps - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 跳过按钮
            if (currentStep < totalSteps - 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        viewModel.completeOnboarding()
                        onComplete()
                    }) {
                        Text("跳过")
                    }
                }
            }

            // 步骤内容
            AnimatedContent(
                targetState = currentStep,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { step ->
                when (step) {
                    0 -> WelcomeStep(
                        onMbti = onStartMbti,
                        onSkip = { currentStep = 1 }
                    )
                    1 -> PetSelectStep(
                        petOptions = petOptions,
                        selected = selectedSpecies,
                        recommendedSpecies = preSelectedSpecies,
                        onSelect = { selectedSpecies = it },
                        onNext = { currentStep = 2 }
                    )
                    2 -> NameStep(
                        petSpecies = selectedSpecies,
                        petName = petName,
                        onNameChange = { petName = it },
                        onStart = {
                            viewModel.finishOnboarding(
                                species = selectedSpecies,
                                name = petName.ifBlank { "小伙伴" },
                                onComplete = onComplete
                            )
                        },
                        isProcessing = isProcessing
                    )
                }
            }
        }
    }
}

// =============================================================================
// Step 1: 欢迎页
// =============================================================================

@Composable
private fun WelcomeStep(onMbti: () -> Unit, onSkip: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.welcome_icon),
            contentDescription = "小伴",
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "欢迎来到小伴",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "你专属的 AI 疗愈伙伴\n用温柔的陪伴，帮你卸下一天的疲惫",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(48.dp))

        // MBTI 人格测试按钮
        Button(
            onClick = onMbti,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("开始MBTI人格测试", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 跳过按钮
        TextButton(onClick = onSkip) {
            Text("跳过，我自己选宠物", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// =============================================================================
// Step 2: 选择宠物
// =============================================================================

@Composable
private fun PetSelectStep(
    petOptions: List<Pair<String, String>>,
    selected: String,
    recommendedSpecies: String? = null,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "选择你的小伙伴",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "它将陪伴你度过每一天",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(28.dp))

        // MBTI 推荐提示
        if (recommendedSpecies != null) {
            val speciesName = petOptions.find { it.first == recommendedSpecies }?.second ?: recommendedSpecies
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = "根据你的MBTI人格，我们推荐 $speciesName 作为你的小伙伴",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 宠物网格
        val columns = 3
        val rows = petOptions.chunked(columns)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { (species, name) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            onClick = { onSelect(species) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected == species)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                if (selected == species) 3.dp else 1.dp
                            )
                        ) {
                            Box(
                                modifier = Modifier.size(76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = petDrawableRes(species)),
                                    contentDescription = name,
                                    modifier = Modifier.size(60.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected == species)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // 补齐不完整行
                repeat(columns - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("选好了", style = MaterialTheme.typography.titleMedium)
        }
    }
}

// =============================================================================
// Step 3: 起名字
// =============================================================================

@Composable
private fun NameStep(
    petSpecies: String,
    petName: String,
    onNameChange: (String) -> Unit,
    onStart: () -> Unit,
    isProcessing: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 宠物图片预览
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = petDrawableRes(petSpecies)),
                contentDescription = null,
                modifier = Modifier.size(110.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "给你的小伙伴起个名字",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "你可以随时在「我的」中修改",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = petName,
            onValueChange = onNameChange,
            label = { Text("小伙伴的名字") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = petName.isNotBlank() && !isProcessing
        ) {
            Text(
                if (isProcessing) "正在准备..." else "开始陪伴之旅",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
