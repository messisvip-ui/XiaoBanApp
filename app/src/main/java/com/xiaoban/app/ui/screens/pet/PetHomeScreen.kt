package com.xiaoban.app.ui.screens.pet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.R

/**
 * 宠物主页 Screen
 *
 * 包含两种模式：
 * - 领养模式：选择宠物种类 + 起名字
 * - 展示模式：显示宠物信息、等级、状态和操作按钮
 */
@Composable
fun PetHomeScreen(
    onOpenChat: () -> Unit = {},
    onOpenMood: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PetHomeViewModel = hiltViewModel()
) {
    val pet by viewModel.pet.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val feedResult by viewModel.feedResult.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // 错误提示
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    // 喂养结果提示
    LaunchedEffect(feedResult) {
        feedResult?.let { result ->
            val msg = buildString {
                append("经验 +${result.expGained}")
                if (result.didLevelUp) {
                    append("  🎉 升级到 Lv.${result.newLevel}!")
                }
            }
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissFeedResult()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                pet == null -> {
                    AdoptPetScreen(viewModel = viewModel)
                }
                else -> {
                    PetDisplayScreen(
                        viewModel = viewModel,
                        onOpenChat = onOpenChat,
                        onOpenMood = onOpenMood
                    )
                }
            }
        }
    }
}

// =============================================================================
// 领养模式
// =============================================================================

/**
 * MVP 阶段可选的三种宠物
 */
private data class PetOption(
    val species: String,
    val name: String,
    val description: String,
    val drawableName: String,
    val enabled: Boolean
)

private val petOptions = listOf(
    PetOption("cat", "橘子", "暖萌治愈型\n温柔撒娇，甜到心坎", "pet_cat_juzi", true),
    PetOption("dog", "豆豆", "元气满满型\n阳光开朗，活力十足", "pet_dog_doudou", true),
    PetOption("plant", "叶叶", "老成智慧型\n从容淡定，句句在理", "pet_plant_yeye", true),
    PetOption("rabbit", "团团", "温柔倾听型", "pet_rabbit_tuantuan", false),
    PetOption("hamster", "球球", "好奇忙碌型", "pet_hamster_qiuqiu", false),
    PetOption("cactus", "刺刺", "傲娇毒舌型", "pet_cactus_cici", false)
)

@Composable
private fun AdoptPetScreen(viewModel: PetHomeViewModel) {
    var selectedSpecies by remember { mutableStateOf<String?>(null) }
    var petName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "选择你的小伙伴",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "它将成为你的专属陪伴助手",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 宠物选择卡片
        petOptions.forEach { option ->
            PetOptionCard(
                option = option,
                isSelected = selectedSpecies == option.species,
                onClick = {
                    if (option.enabled) {
                        selectedSpecies = option.species
                        petName = option.name
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // 选中后显示命名输入和确认按钮
        AnimatedVisibility(
            visible = selectedSpecies != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = petName,
                    onValueChange = { petName = it },
                    label = { Text("给你的小伙伴起个名字") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val species = selectedSpecies ?: return@Button
                        val personality = when (species) {
                            "cat" -> "warm_cute"
                            "dog" -> "energetic"
                            "plant" -> "wise"
                            else -> "warm_cute"
                        }
                        viewModel.adoptPet(species, petName.ifBlank { "小伙伴" }, personality)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = petName.isNotBlank()
                ) {
                    Text(
                        text = "领养 $petName",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PetOptionCard(
    option: PetOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = option.enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (option.enabled) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = getPetDrawableRes(option.species)),
                    contentDescription = option.name,
                    modifier = Modifier.size(52.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${option.name}（${viewModel_getSpeciesName(option.species)}）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (option.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = if (option.enabled) option.description else "即将开放",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            if (isSelected) {
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/** 工具方法：种类中文名 */
private fun viewModel_getSpeciesName(species: String): String = when (species) {
    "cat" -> "小橘猫"
    "dog" -> "小柴犬"
    "rabbit" -> "小兔子"
    "hamster" -> "小仓鼠"
    "cactus" -> "小仙人掌"
    "plant" -> "小绿萝"
    else -> species
}

private fun getPetDrawableRes(species: String): Int = when (species) {
    "cat" -> R.drawable.pet_cat_juzi
    "dog" -> R.drawable.pet_dog_doudou
    "rabbit" -> R.drawable.pet_rabbit_tuantuan
    "hamster" -> R.drawable.pet_hamster_qiuqiu
    "cactus" -> R.drawable.pet_cactus_cici
    "plant" -> R.drawable.pet_plant_yeye
    else -> R.drawable.pet_cat_juzi
}

// =============================================================================
// 宠物展示模式
// =============================================================================

@Composable
private fun PetDisplayScreen(
    viewModel: PetHomeViewModel,
    onOpenChat: () -> Unit,
    onOpenMood: () -> Unit
) {
    val pet = viewModel.pet.collectAsState().value ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 宠物名字和等级
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = pet.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            // 等级标签
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Lv.${pet.level}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // 成长阶段
        Text(
            text = "${viewModel.getSpeciesName(pet.species)} · ${viewModel.getGrowthStage(pet.level)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 宠物图片区域
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = getPetDrawableRes(pet.species)),
                contentDescription = pet.name,
                modifier = Modifier.size(184.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 经验值进度条
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("经验值", style = MaterialTheme.typography.labelMedium)
                Text(
                    "${pet.experience} / ${pet.maxExperience}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { pet.experience.toFloat() / pet.maxExperience.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 亲密度
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("亲密度", style = MaterialTheme.typography.labelMedium)
            Text(
                "${pet.affinity}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 状态指标
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatusBadge("心情", getMoodEmoji(pet.mood), pet.mood)
            StatusBadge("饱食", "🍖", "${pet.hunger}%")
            StatusBadge("精力", "⚡", "${pet.energy}%")
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onOpenChat,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "去树洞聊聊",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onOpenMood,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "记录今天心情",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 关怀行为按钮区域
        Text(
            text = "关怀行为",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 第一行：喝水、散步、护眼
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "💧",
                label = "喝水",
                onClick = { viewModel.feedPet("water") }
            )
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "🚶",
                label = "散步",
                onClick = { viewModel.feedPet("walk") }
            )
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "👀",
                label = "护眼",
                onClick = { viewModel.feedPet("eye_rest") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 第二行：微笑、运动、深呼吸
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "😊",
                label = "微笑",
                onClick = { viewModel.feedPet("smile") }
            )
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "🏃",
                label = "运动",
                onClick = { viewModel.feedPet("exercise") }
            )
            CareActionButton(
                modifier = Modifier.weight(1f),
                emoji = "🧘",
                label = "深呼吸",
                onClick = { viewModel.feedPet("breathe") }
            )
        }
    }
}

@Composable
private fun StatusBadge(label: String, emoji: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CareActionButton(
    modifier: Modifier = Modifier,
    emoji: String,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun getMoodEmoji(mood: String): String = when (mood) {
    "happy" -> "😄"
    "normal" -> "😌"
    "sleepy" -> "😴"
    "sad" -> "😢"
    else -> "😌"
}
