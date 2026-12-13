package com.example.campusmealtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campusmealtracker.domain.NutritionCalculator
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.NutritionSummary
import com.example.campusmealtracker.ui.theme.CarbColor
import com.example.campusmealtracker.ui.theme.FatColor
import com.example.campusmealtracker.ui.theme.ProteinColor
import java.io.File

@Composable
fun MealPhotoThumbnail(
    photoUri: String?,
    contentDescription: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    if (!photoUri.isNullOrBlank()) {
        val model: Any = if (photoUri.startsWith("/")) File(photoUri) else photoUri
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
fun MacroRatioBar(
    summary: NutritionSummary,
    modifier: Modifier = Modifier
) {
    val (cPct, pPct, fPct) = NutritionCalculator.macroRatioPercent(summary)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val totalW = size.width
            val h = size.height
            if (cPct + pPct + fPct == 0) {
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(totalW, h),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )
            } else {
                val cW = totalW * (cPct / 100f)
                val pW = totalW * (pPct / 100f)
                val fW = (totalW - cW - pW).coerceAtLeast(0f)
                drawRect(color = CarbColor, topLeft = Offset.Zero, size = Size(cW, h))
                drawRect(color = ProteinColor, topLeft = Offset(cW, 0f), size = Size(pW, h))
                drawRect(color = FatColor, topLeft = Offset(cW + pW, 0f), size = Size(fW, h))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MacroPill("탄수화물", summary.carbs, cPct, CarbColor)
            MacroPill("단백질", summary.protein, pPct, ProteinColor)
            MacroPill("지방", summary.fat, fPct, FatColor)
        }
    }
}

@Composable
private fun MacroPill(label: String, grams: Double, pct: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$label ${"%.1f".format(grams)}g ($pct%)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DataSourceBanner(dataSourceName: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("data_source_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "영양정보 출처: $dataSourceName",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun MealDetailDialog(
    meal: MealRecord,
    onDismiss: () -> Unit,
    onDelete: (MealRecord) -> Unit
) {
    val total = meal.totalNutrition
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "${meal.date} ${meal.time} · ${meal.mealType.label}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (meal.memo.isNotBlank()) {
                    Text(
                        text = meal.memo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.testTag("meal_detail_dialog")) {
                if (!meal.photoUri.isNullOrBlank()) {
                    MealPhotoThumbnail(
                        photoUri = meal.photoUri,
                        contentDescription = "식사 사진",
                        size = 160.dp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Text(
                    text = "총 섭취 열량: ${"%.0f".format(total.kcal)} kcal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                MacroRatioBar(summary = total)
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "음식 및 반찬 상세",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                meal.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.foodName} (${"%.0f".format(item.grams)}g)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "탄 ${"%.1f".format(item.carbs)}g · 단 ${"%.1f".format(item.protein)}g · 지 ${"%.1f".format(item.fat)}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${"%.0f".format(item.kcal)} kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("닫기")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDelete(meal) }) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("삭제", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
