package com.example.campusmealtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.model.MonthlyAnalysis
import com.example.campusmealtracker.model.NutritionSummary

@Composable
fun AnalysisScreen(
    analysis: MonthlyAnalysis,
    dataSourceName: String,
    modifier: Modifier = Modifier
) {
    val maxMealKcal = MealType.entries
        .maxOfOrNull { analysis.byMealType[it]?.kcal ?: 0.0 }
        ?.coerceAtLeast(1.0) ?: 1.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analysis_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DataSourceBanner(dataSourceName = dataSourceName)
        }

        // 최근 1달(30일) 총 칼로리 & 영양 균형 카드
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monthly_total_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "최근 1달(30일) 식사 분석",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${analysis.startDate} ~ ${analysis.endDate} · 총 ${analysis.mealCount}끼 기록",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "최근 1달 총 열량: ${"%.0f".format(analysis.totalKcal)} kcal",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    MacroRatioBar(summary = analysis.totalNutrition)
                }
            }
        }

        item {
            Text(
                text = "식사 종류별(조식 · 중식 · 석식 · 간식/음료) 영양소 분석",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(MealType.entries) { type ->
            val summary = analysis.byMealType[type] ?: NutritionSummary.ZERO
            val count = analysis.mealCountByType[type] ?: 0
            MealTypeAnalysisCard(
                mealType = type,
                count = count,
                summary = summary,
                maxKcal = maxMealKcal
            )
        }
    }
}

@Composable
private fun MealTypeAnalysisCard(
    mealType: MealType,
    count: Int,
    summary: NutritionSummary,
    maxKcal: Double
) {
    val barColor = when (mealType) {
        MealType.BREAKFAST -> Color(0xFF10B981)
        MealType.LUNCH -> Color(0xFFD95D39)
        MealType.DINNER -> Color(0xFF3B82F6)
        MealType.SNACK -> Color(0xFF8B5CF6)
    }
    val ratio = (summary.kcal / maxKcal).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("meal_type_card_${mealType.name}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${mealType.label} (${count}끼)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${"%.0f".format(summary.kcal)} kcal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }
            Spacer(Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
                if (ratio > 0f) {
                    drawRoundRect(
                        color = barColor,
                        size = Size(size.width * ratio, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            MacroRatioBar(summary = summary)
        }
    }
}
