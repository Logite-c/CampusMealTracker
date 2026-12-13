package com.example.campusmealtracker.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.campusmealtracker.model.FoodItem
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.viewmodel.InputFormState
import java.io.File
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMealScreen(
    inputState: InputFormState,
    categories: List<String>,
    filteredFoods: List<FoodItem>,
    dataSourceName: String,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onPhotoSelected: (String?) -> Unit,
    onMemoChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAddFood: (FoodItem, Double) -> Unit,
    onRemoveFood: (Int) -> Unit,
    onSaveMeal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var gramsInput by remember { mutableStateOf("200") }
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyUriToInternalStorage(context, uri)
            onPhotoSelected(savedPath ?: uri.toString())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("add_meal_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. 실시간 영양소 미리보기 카드 (항상 상단에서 확인 가능)
        item {
            val preview = inputState.previewNutrition
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nutrition_preview_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "실시간 영양소 미리보기",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${"%.0f".format(preview.kcal)} kcal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("preview_kcal_text")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    MacroRatioBar(summary = preview)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "출처: $dataSourceName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. 날짜/시간/식사종류/사진
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "식사 정보",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inputState.date,
                            onValueChange = onDateChange,
                            label = { Text("날짜 (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = inputState.time,
                            onValueChange = onTimeChange,
                            label = { Text("시간 (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MealType.entries.forEach { type ->
                            FilterChip(
                                selected = inputState.mealType == type,
                                onClick = { onMealTypeChange(type) },
                                label = { Text(type.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MealPhotoThumbnail(
                            photoUri = inputState.photoUri,
                            contentDescription = "선택된 음식 사진",
                            size = 56.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (inputState.photoUri == null) "음식 사진 선택" else "사진 변경")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputState.memo,
                        onValueChange = onMemoChange,
                        label = { Text("식사 메모 (선택 · 예: 학생식당 백반)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 3. 담은 음식/반찬 목록
        if (inputState.draftEntries.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "담은 음식 및 반찬 (${inputState.draftEntries.size}개)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        inputState.draftEntries.forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.foodName} (${"%.0f".format(entry.grams)}g)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${"%.0f".format(entry.kcal)} kcal · 탄 ${"%.1f".format(entry.carbs)}g 단 ${"%.1f".format(entry.protein)}g 지 ${"%.1f".format(entry.fat)}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onRemoveFood(idx) }) {
                                    Icon(Icons.Default.Close, contentDescription = "제거")
                                }
                            }
                            if (idx < inputState.draftEntries.lastIndex) HorizontalDivider()
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onSaveMeal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_meal_button")
                        ) {
                            Text("이 식사 저장하기")
                        }
                    }
                }
            }
        }

        // 4. 음식 & 반찬 검색 (식약처 100종 DB)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "음식 · 반찬 추가 (100종 DB)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            label = { Text("음식/반찬 검색 (예: 쌀밥, 김치찌개)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("food_search_input")
                        )
                        OutlinedTextField(
                            value = gramsInput,
                            onValueChange = { gramsInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("섭취량(g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(0.7f)
                                .testTag("grams_input")
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "음식 카드를 터치하면 섭취량(g)을 직접 조절해 담을 수 있습니다.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = inputState.selectedCategory == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat) }
                            )
                        }
                    }
                    if (selectedFood != null) {
                        Spacer(Modifier.height(6.dp))
                        val f = selectedFood!!
                        val g = gramsInput.toDoubleOrNull() ?: f.servingGrams.toDouble()
                        Button(
                            onClick = {
                                onAddFood(f, g)
                                selectedFood = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_add_food_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("'${f.name}' ${"%.0f".format(g)}g 담기")
                        }
                    }
                }
            }
        }

        items(filteredFoods, key = { it.id }) { food ->
            val isSelected = selectedFood?.id == food.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_item_${food.id}")
                    .clickable {
                        selectedFood = food
                        gramsInput = food.servingGrams.toString()
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${food.name} · ${food.category}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "100g당 ${"%.0f".format(food.kcalPer100g)}kcal (기본 1인분 ${food.servingGrams}g)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            selectedFood = food
                            gramsInput = food.servingGrams.toString()
                            onAddFood(food, food.servingGrams.toDouble())
                        },
                        modifier = Modifier.testTag("quick_add_food_${food.id}")
                    ) {
                        Text("+ ${food.servingGrams}g")
                    }
                }
            }
        }
    }
}

private fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
    return runCatching {
        val dir = File(context.filesDir, "meal_photos").apply { mkdirs() }
        val target = File(dir, "meal_${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        target.absolutePath
    }.getOrNull()
}
