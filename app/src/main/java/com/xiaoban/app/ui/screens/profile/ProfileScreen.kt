package com.xiaoban.app.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * 个人资料编辑页
 *
 * 教师可以填写或修改个人信息，这些信息会被注入到 System Prompt 中，
 * 让 AI 宠物更了解主人，提供更精准的陪伴和建议。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profile by viewModel.profile.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveResult by viewModel.saveResult.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // 表单字段（从 profile 初始化）
    var name by remember(profile) { mutableStateOf(profile?.name ?: "") }
    var subject by remember(profile) { mutableStateOf(profile?.subject ?: "") }
    var grade by remember(profile) { mutableStateOf(profile?.grade ?: "") }
    var teachingYearsStr by remember(profile) {
        mutableStateOf(profile?.teachingYears?.toString() ?: "")
    }
    var schoolType by remember(profile) { mutableStateOf(profile?.schoolType ?: "") }
    var stressSource by remember(profile) { mutableStateOf(profile?.stressSource ?: "") }
    var personalityType by remember(profile) { mutableStateOf(profile?.personalityType ?: "") }
    var preferredCommunication by remember(profile) {
        mutableStateOf(profile?.preferredCommunication ?: "")
    }
    var birthday by remember(profile) { mutableStateOf(profile?.birthday ?: "") }
    var location by remember(profile) { mutableStateOf(profile?.location ?: "") }
    var ethnicity by remember(profile) { mutableStateOf(profile?.ethnicity ?: "") }
    // 纪念日列表（解析管道分隔的字符串）
    val anniversaries = remember(profile) {
        val dates = (profile?.anniversaryDate ?: "").split("|").filter { it.isNotBlank() }
        val names = (profile?.anniversaryName ?: "").split("|").filter { it.isNotBlank() }
        val list = mutableStateListOf<Pair<String, String>>()
        val maxLen = maxOf(dates.size, names.size)
        for (i in 0 until maxLen) {
            list.add(Pair(dates.getOrElse(i) { "" }, names.getOrElse(i) { "" }))
        }
        if (list.isEmpty()) list.add(Pair("", ""))
        list
    }

    LaunchedEffect(error) { error?.let { snackbarHostState.showSnackbar(it); viewModel.dismissError() } }
    LaunchedEffect(saveResult) {
        saveResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissSaveResult()
            onSaved()
        }
    }

    // 头像选择器
    var avatarUri by remember(profile) { mutableStateOf(profile?.avatarUri) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            avatarUri = it.toString()
        }
    }

    // 下拉选项
    val schoolTypes = listOf("", "公立", "私立", "特殊教育")
    val personalityTypes = listOf("", "内向", "外向", "中性")
    val communicationTypes = listOf("", "先倾听再建议", "直接给建议", "纯倾听")
    val stressSources = listOf(
        "" to "请选择",
        "学生行为管理" to "学生行为管理",
        "教学考核压力" to "教学考核压力",
        "家校沟通" to "家校沟通",
        "工作量过大" to "工作量过大",
        "职业倦怠" to "职业倦怠",
        "人际关系" to "人际关系",
        "其他" to "其他"
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("个人资料") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 头像
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .then(
                            if (avatarUri != null) Modifier else Modifier
                        )
                ) {
                    if (avatarUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(avatarUri),
                            contentDescription = "头像",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "默认头像",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { imagePicker.launch("image/*") }) {
                    Text("更换头像")
                }
            }

            Text(
                text = "这些信息将帮助你的小伙伴更懂你",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 姓名
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("姓名 / 昵称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 学科 + 年级
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("任教学科") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("任教年级") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // 教龄
            OutlinedTextField(
                value = teachingYearsStr,
                onValueChange = { teachingYearsStr = it.filter { c -> c.isDigit() } },
                label = { Text("教龄（年）") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // 学校类型
            DropdownSelector(
                label = "学校类型",
                value = schoolType,
                options = schoolTypes,
                displayMap = { it.ifBlank { "请选择" } },
                onSelected = { schoolType = it }
            )

            // 性格类型
            DropdownSelector(
                label = "性格自评",
                value = personalityType,
                options = personalityTypes,
                displayMap = { it.ifBlank { "请选择" } },
                onSelected = { personalityType = it }
            )

            // 沟通偏好
            DropdownSelector(
                label = "喜欢的沟通方式",
                value = preferredCommunication,
                options = communicationTypes,
                displayMap = { it.ifBlank { "请选择" } },
                onSelected = { preferredCommunication = it }
            )

            // 压力来源
            DropdownSelector(
                label = "当前最大的压力来源",
                value = stressSource,
                options = stressSources.map { it.first },
                displayMap = { key -> stressSources.firstOrNull { it.first == key }?.second ?: key.ifBlank { "请选择" } },
                onSelected = { stressSource = it }
            )

            // 生日
            OutlinedTextField(
                value = birthday,
                onValueChange = { birthday = it },
                label = { Text("生日 (MM-DD)") },
                placeholder = { Text("例如 09-10") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            // 居住地
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("居住地") },
                placeholder = { Text("例如 广州") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            // 民族
            OutlinedTextField(
                value = ethnicity,
                onValueChange = { ethnicity = it },
                label = { Text("民族") },
                placeholder = { Text("例如 汉族") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            // 纪念日（支持多个）
            Text(
                text = "🎗 特殊纪念日",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            anniversaries.forEachIndexed { index, entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = entry.first,
                        onValueChange = { newVal ->
                            anniversaries[index] = Pair(newVal, entry.second)
                        },
                        label = { Text("日期 (MM-DD)") },
                        placeholder = { Text("01-01") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = entry.second,
                        onValueChange = { newVal ->
                            anniversaries[index] = Pair(entry.first, newVal)
                        },
                        label = { Text("名称") },
                        placeholder = { Text("纪念日") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                    IconButton(onClick = {
                        anniversaries.removeAt(index)
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            TextButton(onClick = {
                anniversaries.add(Pair("", ""))
            }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("添加纪念日")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 保存按钮
            Button(
                onClick = {
                    val years = teachingYearsStr.toIntOrNull()
                    viewModel.saveProfile(
                        name = name,
                        subject = subject.ifBlank { null },
                        grade = grade.ifBlank { null },
                        teachingYears = years,
                        schoolType = schoolType.ifBlank { null },
                        stressSource = stressSource.ifBlank { null },
                        personalityType = personalityType.ifBlank { null },
                        preferredCommunication = preferredCommunication.ifBlank { null },
                        birthday = birthday.ifBlank { null },
                        location = location.ifBlank { null },
                        ethnicity = ethnicity.ifBlank { null },
                        anniversaryDate = anniversaries.map { it.first }.joinToString("|").ifBlank { null },
                        anniversaryName = anniversaries.map { it.second }.joinToString("|").ifBlank { null },
                        avatarUri = avatarUri
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = name.isNotBlank() && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp).width(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("保存资料")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownSelector(
    label: String,
    value: String,
    options: List<String>,
    displayMap: (String) -> String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = displayMap(value),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayMap(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
