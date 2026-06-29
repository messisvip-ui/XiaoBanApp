package com.xiaoban.app.ui.screens.pet

import com.xiaoban.app.R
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.ui.components.petDrawableRes

/**
 * 宠物管理页
 *
 * 展示当前宠物详情，支持放弃当前宠物并领养新的小伙伴。
 * 包含两个模式：
 * - 查看模式：展示当前宠物信息和状态
 * - 更换模式：选择新宠物种类并命名
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetManageScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PetManageViewModel = hiltViewModel()
) {
    val pet by viewModel.pet.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val resultMessage by viewModel.resultMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // 是否在"选择新宠物"模式
    var showAdoptFlow by remember { mutableStateOf(false) }
    // 确认放弃对话框
    var showAbandonDialog by remember { mutableStateOf(false) }
    // 选中的新宠物种类
    var selectedSpecies by remember { mutableStateOf<String?>(null) }
    var newPetName by remember { mutableStateOf("") }

    // 错误提示
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    // 结果提示
    LaunchedEffect(resultMessage) {
        resultMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissResult()
        }
    }

    // 放弃确认对话框
    if (showAbandonDialog && pet != null) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text("确认放弃") },
            text = {
                Text("你确定要和「${pet!!.name}」告别吗？所有游戏进度都会被保留，你将可以领养新的小伙伴。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        viewModel.abandonPet()
                    }
                ) {
                    Text("确认放弃", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text("再想想")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("宠物管理") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier.statusBarsPadding()
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading && pet == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                showAdoptFlow || pet == null -> {
                    AdoptNewPetContent(
                        selectedSpecies = selectedSpecies,
                        newPetName = newPetName,
                        onSpeciesSelected = { species, name ->
                            selectedSpecies = species
                            newPetName = name
                        },
                        onNameChanged = { newPetName = it },
                        onAdopt = {
                            val s = selectedSpecies ?: return@AdoptNewPetContent
                            val personality = speciesToPersonality(s)
                            viewModel.adoptPet(s, newPetName.ifBlank { "小伙伴" }, personality)
                            showAdoptFlow = false
                        },
                        onCancel = {
                            if (pet != null) {
                                showAdoptFlow = false
                            } else {
                                onBack()
                            }
                        },
                        isProcessing = isLoading
                    )
                }
                else -> {
                    CurrentPetContent(
                        pet = pet!!,
                        onChangePet = { showAdoptFlow = true },
                        onAbandonPet = { showAbandonDialog = true }
                    )
                }
            }
        }
    }
}

// =============================================================================
// 当前宠物展示
// =============================================================================

@Composable
private fun CurrentPetContent(
    pet: PetInfo,
    onChangePet: () -> Unit,
    onAbandonPet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // 宠物图片
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = petDrawableRes(pet.species, pet.level)),
                contentDescription = pet.name,
                modifier = Modifier.size(164.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 宠物名字 + 等级
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pet.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Lv.${pet.level}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${PetManageViewModel.speciesName(pet.species)} · ${PetManageViewModel.growthStage(pet.level)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 经验进度
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("经验值", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${pet.experience} / ${pet.maxExperience}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (pet.experience.toFloat() / pet.maxExperience.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 状态卡片
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("亲密度", "${pet.affinity}", Modifier.weight(1f))
            StatCard("心情", iconRes = moodIcon(pet.mood), modifier = Modifier.weight(1f))
            StatCard("精力", "${pet.energy}%", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 操作按钮
        Button(
            onClick = onChangePet,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("更换小伙伴", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onAbandonPet,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("放弃领养", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String? = null,
    modifier: Modifier = Modifier,
    iconRes: Int? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(28.dp),
                    contentScale = ContentScale.Fit
                )
            } else if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// =============================================================================
// 领养新宠物
// =============================================================================

private data class PetSpeciesOption(val species: String, val defaultName: String, val description: String)
private val petOptions = listOf(
    PetSpeciesOption("cat", "橘子", "暖萌治愈型 · 温柔撒娇"),
    PetSpeciesOption("dog", "豆豆", "元气满满型 · 阳光活力"),
    PetSpeciesOption("rabbit", "团团", "温柔倾听型 · 轻声陪伴"),
    PetSpeciesOption("hamster", "球球", "好奇忙碌型 · 灵动活泼"),
    PetSpeciesOption("cactus", "刺刺", "傲娇守护型 · 嘴硬心软"),
    PetSpeciesOption("plant", "叶叶", "老成智慧型 · 从容淡定")
)

@Composable
private fun AdoptNewPetContent(
    selectedSpecies: String?,
    newPetName: String,
    onSpeciesSelected: (String, String) -> Unit,
    onNameChanged: (String) -> Unit,
    onAdopt: () -> Unit,
    onCancel: () -> Unit,
    isProcessing: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "选择新的小伙伴",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "它将接替你之前的宠物继续陪伴你",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 宠物选项网格 (2列)
        val rows = petOptions.chunked(2)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { option ->
                    PetSelectCard(
                        option = option,
                        isSelected = selectedSpecies == option.species,
                        onClick = { onSpeciesSelected(option.species, option.defaultName) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // 如果最后一行只有一个，补一个空白
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // 命名与确认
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
                    value = newPetName,
                    onValueChange = onNameChanged,
                    label = { Text("给新伙伴起个名字") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onAdopt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = newPetName.isNotBlank() && !isProcessing
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = "领养 $newPetName",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onCancel) {
                    Text("先不换了")
                }
            }
        }
    }
}

@Composable
private fun PetSelectCard(
    option: PetSpeciesOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 3.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = petDrawableRes(option.species)),
                    contentDescription = option.defaultName,
                    modifier = Modifier.size(60.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = option.defaultName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = PetManageViewModel.speciesName(option.species),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = option.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

// =============================================================================
// 工具方法
// =============================================================================

private fun speciesToPersonality(species: String): String = when (species) {
    "cat" -> "warm_cute"
    "dog" -> "energetic"
    "rabbit" -> "gentle_listener"
    "hamster" -> "curious_busy"
    "cactus" -> "tsundere_guard"
    "plant" -> "wise"
    else -> "warm_cute"
}

private fun moodIcon(mood: String): Int = when (mood) {
    "happy" -> R.drawable.ic_pet_happy
    "normal" -> R.drawable.ic_pet_normal
    "sleepy" -> R.drawable.ic_pet_sleepy
    "sad" -> R.drawable.ic_pet_sad
    else -> R.drawable.ic_pet_normal
}
