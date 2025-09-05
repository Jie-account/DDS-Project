package com.team9.fitness.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.team9.fitness.data.service.AuthService
import com.team9.fitness.data.repository.UserRepository
import com.team9.fitness.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("个人信息", "设置")

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部导航栏
        TopAppBar(
            title = { Text("个人中心") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            }
        )

        // 标签页
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        // 内容区域
        when (selectedTab) {
            0 -> PersonalInfoTab()
            1 -> SettingsTab()
        }
    }
}

@Composable
fun PersonalInfoTab() {
    val profileViewModel: ProfileViewModel = viewModel()
    val authService: AuthService = viewModel()
    
    var name by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }
    
    val profileState by profileViewModel.profileState.collectAsState()
    val currentUser = authService.getCurrentUser()
    val currentUserId = currentUser?.id
    
    // 加载用户个人信息
    LaunchedEffect(currentUserId) {
        currentUserId?.let { userId ->
            profileViewModel.loadUserProfile(userId)
        }
    }
    
    // 更新UI状态
    LaunchedEffect(profileState.userProfile) {
        profileState.userProfile?.let { profile ->
            name = profile.name
            height = profile.height.toString()
            weight = profile.weight.toString()
            gender = profile.gender
            birthday = profile.birthday
            location = profile.location
            description = profile.des
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // 头像和基本信息
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "头像",
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = location,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            // 个人信息编辑
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "个人信息",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { 
                                if (isEditing) {
                                    // 保存个人信息
                                    currentUserId?.let { userId ->
                                        profileViewModel.saveUserProfile(
                                            userId = userId,
                                            name = name,
                                            height = height.toDoubleOrNull() ?: 0.0,
                                            weight = weight.toDoubleOrNull() ?: 0.0,
                                            gender = gender,
                                            birthday = birthday,
                                            location = location,
                                            description = description
                                        )
                                    }
                                }
                                isEditing = !isEditing
                            }
                        ) {
                            Text(if (isEditing) "保存" else "编辑")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 姓名
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("姓名") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        enabled = isEditing,
                        singleLine = true
                    )

                    // 身高体重
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("身高(cm)") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing,
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("体重(kg)") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing,
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 性别和生日
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = { gender = it },
                            label = { Text("性别") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing,
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = birthday,
                            onValueChange = { birthday = it },
                            label = { Text("生日") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing,
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 所在地
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("所在地") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        enabled = isEditing,
                        singleLine = true
                    )

                    // 个人描述
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("个人描述") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        enabled = isEditing,
                        maxLines = 4
                    )
                }
            }
        }

        item {
            // 运动统计
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "运动统计",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem("总运动", "15", "次")
                        StatItem("总时长", "25", "小时")
                        StatItem("消耗卡路里", "1250", "卡")
                        StatItem("连续天数", "7", "天")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab() {
    val settingsItems = listOf(
        SettingsItem("通知设置", "管理推送通知", Icons.Default.Notifications),
        SettingsItem("隐私设置", "管理隐私选项", Icons.Default.PrivacyTip),
        SettingsItem("数据同步", "同步运动数据", Icons.Default.Sync),
        SettingsItem("关于应用", "版本信息和帮助", Icons.Default.Info),
        SettingsItem("退出登录", "退出当前账户", Icons.Default.ExitToApp)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(settingsItems) { item ->
            SettingsCard(item)
        }
    }
}

@Composable
fun StatItem(label: String, value: String, unit: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = unit,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SettingsCard(item: SettingsItem) {
    Card(
        onClick = { /* TODO: 处理设置项点击 */ },
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "进入",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class SettingsItem(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
