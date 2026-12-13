package com.example.campusmealtracker.model

enum class MealType(val label: String) {
    BREAKFAST("조식"),
    LUNCH("중식"),
    DINNER("석식"),
    SNACK("간식/음료")
}

data class FoodItem(
    val id: Int,
    val name: String,
    val category: String,
    val servingGrams: Int,
    val kcalPer100g: Double,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double
)

data class NutritionSummary(
    val kcal: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double
) {
    operator fun plus(other: NutritionSummary): NutritionSummary = NutritionSummary(
        kcal = kcal + other.kcal,
        carbs = carbs + other.carbs,
        protein = protein + other.protein,
        fat = fat + other.fat
    )

    companion object {
        val ZERO = NutritionSummary(0.0, 0.0, 0.0, 0.0)
    }
}

data class MealFoodEntry(
    val foodName: String,
    val grams: Double,
    val kcal: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double
)

data class MealRecord(
    val id: Long = 0,
    val date: String,
    val time: String,
    val mealType: MealType,
    val photoUri: String? = null,
    val memo: String = "",
    val items: List<MealFoodEntry>
) {
    val totalNutrition: NutritionSummary
        get() = NutritionSummary(
            kcal = items.sumOf { it.kcal },
            carbs = items.sumOf { it.carbs },
            protein = items.sumOf { it.protein },
            fat = items.sumOf { it.fat }
        )
}

data class DailySummary(
    val date: String,
    val mealCount: Int,
    val totalNutrition: NutritionSummary,
    val meals: List<MealRecord>
)

data class MonthlyAnalysis(
    val startDate: String,
    val endDate: String,
    val totalKcal: Double,
    val totalNutrition: NutritionSummary,
    val mealCount: Int,
    val byMealType: Map<MealType, NutritionSummary>,
    val mealCountByType: Map<MealType, Int>
)
