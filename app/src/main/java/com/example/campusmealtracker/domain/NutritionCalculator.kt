package com.example.campusmealtracker.domain

import com.example.campusmealtracker.model.DailySummary
import com.example.campusmealtracker.model.FoodItem
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.model.MonthlyAnalysis
import com.example.campusmealtracker.model.NutritionSummary
import java.time.LocalDate
import kotlin.math.roundToInt

object NutritionCalculator {

    fun calculateForGrams(food: FoodItem, grams: Double): NutritionSummary {
        if (grams <= 0.0) return NutritionSummary.ZERO
        val factor = grams / 100.0
        return NutritionSummary(
            kcal = food.kcalPer100g * factor,
            carbs = food.carbsPer100g * factor,
            protein = food.proteinPer100g * factor,
            fat = food.fatPer100g * factor
        )
    }

    fun toMealFoodEntry(food: FoodItem, grams: Double): MealFoodEntry {
        val summary = calculateForGrams(food, grams)
        return MealFoodEntry(
            foodName = food.name,
            grams = grams.coerceAtLeast(0.0),
            kcal = summary.kcal,
            carbs = summary.carbs,
            protein = summary.protein,
            fat = summary.fat
        )
    }

    fun sumEntries(entries: List<MealFoodEntry>): NutritionSummary {
        var total = NutritionSummary.ZERO
        for (entry in entries) {
            total += NutritionSummary(entry.kcal, entry.carbs, entry.protein, entry.fat)
        }
        return total
    }

    fun groupDailySummaries(meals: List<MealRecord>): List<DailySummary> {
        return meals
            .groupBy { it.date }
            .entries
            .sortedByDescending { it.key }
            .map { (date, dayMeals) ->
                val sortedMeals = dayMeals.sortedWith(
                    compareByDescending<MealRecord> { it.time }.thenByDescending { it.id }
                )
                val total = sortedMeals.fold(NutritionSummary.ZERO) { acc, r -> acc + r.totalNutrition }
                DailySummary(
                    date = date,
                    mealCount = sortedMeals.size,
                    totalNutrition = total,
                    meals = sortedMeals
                )
            }
    }

    fun analyzeRecentMonth(
        meals: List<MealRecord>,
        referenceDate: LocalDate = LocalDate.now()
    ): MonthlyAnalysis {
        val start = referenceDate.minusDays(29)
        val filtered = meals.filter { record ->
            val parsed = runCatching { LocalDate.parse(record.date) }.getOrNull()
            parsed != null && !parsed.isBefore(start) && !parsed.isAfter(referenceDate)
        }

        val byType = MealType.entries.associateWith { NutritionSummary.ZERO }.toMutableMap()
        val countByType = MealType.entries.associateWith { 0 }.toMutableMap()
        var total = NutritionSummary.ZERO

        for (record in filtered) {
            val n = record.totalNutrition
            total += n
            byType[record.mealType] = (byType[record.mealType] ?: NutritionSummary.ZERO) + n
            countByType[record.mealType] = (countByType[record.mealType] ?: 0) + 1
        }

        return MonthlyAnalysis(
            startDate = start.toString(),
            endDate = referenceDate.toString(),
            totalKcal = total.kcal,
            totalNutrition = total,
            mealCount = filtered.size,
            byMealType = byType,
            mealCountByType = countByType
        )
    }

    fun macroRatioPercent(summary: NutritionSummary): Triple<Int, Int, Int> {
        val cKcal = summary.carbs * 4.0
        val pKcal = summary.protein * 4.0
        val fKcal = summary.fat * 9.0
        val total = cKcal + pKcal + fKcal
        if (total <= 0.0) return Triple(0, 0, 0)
        val cPct = ((cKcal / total) * 100.0).roundToInt()
        val pPct = ((pKcal / total) * 100.0).roundToInt()
        val fPct = (100 - cPct - pPct).coerceAtLeast(0)
        return Triple(cPct, pPct, fPct)
    }
}
