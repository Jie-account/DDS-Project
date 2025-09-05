package com.team9.fitness.ui.screens.diet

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("饮食记录", "添加食物")

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部导航栏
        TopAppBar(
            title = { Text("饮食管理") },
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
            0 -> DietRecordTab()
            1 -> AddFoodTab()
        }
    }
}

@Composable
fun DietRecordTab() {
    val dietRecords = remember {
        listOf(
            DietRecordItem("早餐", "大米", "200g", "260卡路里", "08:00"),
            DietRecordItem("早餐", "鸡蛋", "100g", "155卡路里", "08:00"),
            DietRecordItem("午餐", "鸡肉", "150g", "247卡路里", "12:00"),
            DietRecordItem("午餐", "黄瓜", "100g", "16卡路里", "12:00"),
            DietRecordItem("晚餐", "苹果", "200g", "104卡路里", "18:00")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 今日营养统计
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "今日营养统计",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NutritionItem("总卡路里", "782", "卡")
                    NutritionItem("蛋白质", "45.2", "g")
                    NutritionItem("碳水化合物", "62.1", "g")
                    NutritionItem("脂肪", "18.3", "g")
                }
            }
        }

        // 饮食记录列表
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dietRecords) { record ->
                DietRecordCard(record)
            }
        }
    }
}

@Composable
fun AddFoodTab() {
    val foodCategories = listOf("主食", "蛋白质", "蔬菜", "水果", "乳制品", "坚果", "油脂", "调味品")
    val foods = remember {
        mapOf(
            "主食" to listOf("大米", "面粉", "面条", "面包"),
            "蛋白质" to listOf("鸡蛋", "牛肉", "猪肉", "鸡肉", "鱼肉", "豆腐"),
            "蔬菜" to listOf("黄瓜", "西红柿", "菠菜", "胡萝卜", "白菜", "土豆"),
            "水果" to listOf("苹果", "香蕉", "橙子", "葡萄", "草莓"),
            "乳制品" to listOf("牛奶", "酸奶", "奶酪"),
            "坚果" to listOf("花生", "核桃", "杏仁"),
            "油脂" to listOf("橄榄油", "菜籽油", "大豆油"),
            "调味品" to listOf("蜂蜜", "白糖", "食盐", "酱油")
        )
    }

    var selectedCategory by remember { mutableStateOf("主食") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "添加食物",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 食物分类选择
        LazyColumn(
            modifier = Modifier
                .height(120.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(foodCategories) { category ->
                FilterChip(
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    selected = selectedCategory == category
                )
            }
        }

        // 食物列表
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(foods[selectedCategory] ?: emptyList()) { food ->
                FoodItemCard(
                    foodName = food,
                    onClick = {
                        // TODO: 添加食物到饮食记录
                    }
                )
            }
        }
    }
}

@Composable
fun NutritionItem(label: String, value: String, unit: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = unit,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun DietRecordCard(record: DietRecordItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.mealType,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = record.foodName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${record.amount} • ${record.calories}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = record.time,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FoodItemCard(
    foodName: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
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
                imageVector = Icons.Default.Restaurant,
                contentDescription = foodName,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = foodName,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

data class DietRecordItem(
    val mealType: String,
    val foodName: String,
    val amount: String,
    val calories: String,
    val time: String
)
