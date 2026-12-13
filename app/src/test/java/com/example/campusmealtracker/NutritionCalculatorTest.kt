package com.example.campusmealtracker

import com.example.campusmealtracker.data.MfdsFoodRepository
import com.example.campusmealtracker.domain.NutritionCalculator
import com.example.campusmealtracker.model.FoodItem
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.model.NutritionSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NutritionCalculatorTest {

    private val sampleRice = FoodItem(
        id = 1,
        name = "쌀밥(백미밥)",
        category = "밥/면류",
        servingGrams = 210,
        kcalPer100g = 143.0,
        carbsPer100g = 31.4,
        proteinPer100g = 2.6,
        fatPer100g = 0.3
    )

    @Test
    fun calculateForGrams_100g_matchesPer100gExactly() {
        val res = NutritionCalculator.calculateForGrams(sampleRice, 100.0)
        assertEquals(143.0, res.kcal, 0.01)
        assertEquals(31.4, res.carbs, 0.01)
        assertEquals(2.6, res.protein, 0.01)
        assertEquals(0.3, res.fat, 0.01)
    }

    @Test
    fun calculateForGrams_210g_scalesProportionalNutrients() {
        val res = NutritionCalculator.calculateForGrams(sampleRice, 210.0)
        assertEquals(300.3, res.kcal, 0.01)
        assertEquals(65.94, res.carbs, 0.01)
        assertEquals(5.46, res.protein, 0.01)
        assertEquals(0.63, res.fat, 0.01)
    }

    @Test
    fun calculateForGrams_zeroOrNegative_returnsZero() {
        assertEquals(NutritionSummary.ZERO, NutritionCalculator.calculateForGrams(sampleRice, 0.0))
        assertEquals(NutritionSummary.ZERO, NutritionCalculator.calculateForGrams(sampleRice, -50.0))
    }

    @Test
    fun sumEntries_combinesMainAndSideDishesAccurately() {
        val entries = listOf(
            MealFoodEntry("쌀밥", 210.0, 300.3, 65.94, 5.46, 0.63),
            MealFoodEntry("김치찌개", 350.0, 238.0, 13.3, 16.1, 13.3),
            MealFoodEntry("배추김치", 50.0, 14.0, 2.3, 0.9, 0.15)
        )
        val total = NutritionCalculator.sumEntries(entries)
        assertEquals(552.3, total.kcal, 0.01)
        assertEquals(81.54, total.carbs, 0.01)
        assertEquals(22.46, total.protein, 0.01)
        assertEquals(14.08, total.fat, 0.01)
    }

    @Test
    fun groupDailySummaries_groupsByDateDescendingAndCountsMeals() {
        val meals = listOf(
            MealRecord(1, "2026-12-10", "08:30", MealType.BREAKFAST, items = listOf(MealFoodEntry("우유", 200.0, 124.0, 9.6, 6.4, 6.8))),
            MealRecord(2, "2026-12-12", "12:10", MealType.LUNCH, items = listOf(MealFoodEntry("비빔밥", 400.0, 568.0, 89.6, 20.8, 13.6))),
            MealRecord(3, "2026-12-12", "18:30", MealType.DINNER, items = listOf(MealFoodEntry("된장찌개", 350.0, 182.0, 15.4, 13.65, 7.35)))
        )
        val daily = NutritionCalculator.groupDailySummaries(meals)
        assertEquals(2, daily.size)
        assertEquals("2026-12-12", daily[0].date)
        assertEquals(2, daily[0].mealCount)
        assertEquals(750.0, daily[0].totalNutrition.kcal, 0.01)
        assertEquals("2026-12-10", daily[1].date)
        assertEquals(1, daily[1].mealCount)
    }

    @Test
    fun analyzeRecentMonth_respects30DayBoundary() {
        val ref = LocalDate.of(2026, 12, 13)
        val inDay0 = MealRecord(1, ref.toString(), "12:00", MealType.LUNCH, items = listOf(MealFoodEntry("A", 100.0, 500.0, 50.0, 20.0, 10.0)))
        val inDay29 = MealRecord(2, ref.minusDays(29).toString(), "08:00", MealType.BREAKFAST, items = listOf(MealFoodEntry("B", 100.0, 300.0, 40.0, 10.0, 5.0)))
        val outDay30 = MealRecord(3, ref.minusDays(30).toString(), "19:00", MealType.DINNER, items = listOf(MealFoodEntry("C", 100.0, 900.0, 90.0, 30.0, 20.0)))

        val analysis = NutritionCalculator.analyzeRecentMonth(listOf(inDay0, inDay29, outDay30), ref)
        assertEquals(2, analysis.mealCount)
        assertEquals(800.0, analysis.totalKcal, 0.01)
    }

    @Test
    fun analyzeRecentMonth_separatesAllFourMealTypes() {
        val ref = LocalDate.of(2026, 12, 13)
        val meals = listOf(
            MealRecord(1, ref.toString(), "08:00", MealType.BREAKFAST, items = listOf(MealFoodEntry("A", 100.0, 300.0, 40.0, 10.0, 5.0))),
            MealRecord(2, ref.toString(), "12:00", MealType.LUNCH, items = listOf(MealFoodEntry("B", 100.0, 600.0, 70.0, 30.0, 15.0))),
            MealRecord(3, ref.toString(), "18:00", MealType.DINNER, items = listOf(MealFoodEntry("C", 100.0, 500.0, 60.0, 25.0, 12.0))),
            MealRecord(4, ref.toString(), "15:00", MealType.SNACK, items = listOf(MealFoodEntry("D", 100.0, 200.0, 25.0, 5.0, 8.0)))
        )
        val analysis = NutritionCalculator.analyzeRecentMonth(meals, ref)
        assertEquals(300.0, analysis.byMealType[MealType.BREAKFAST]!!.kcal, 0.01)
        assertEquals(600.0, analysis.byMealType[MealType.LUNCH]!!.kcal, 0.01)
        assertEquals(500.0, analysis.byMealType[MealType.DINNER]!!.kcal, 0.01)
        assertEquals(200.0, analysis.byMealType[MealType.SNACK]!!.kcal, 0.01)
        assertEquals(1600.0, analysis.totalKcal, 0.01)
    }

    @Test
    fun macroRatioPercent_computesCaloriePercentagesCorrectly() {
        // 50g carbs (200 kcal), 25g protein (100 kcal), 11.11g fat (~100 kcal) -> 50 / 25 / 25
        val summary = NutritionSummary(kcal = 400.0, carbs = 50.0, protein = 25.0, fat = 100.0 / 9.0)
        val (c, p, f) = NutritionCalculator.macroRatioPercent(summary)
        assertEquals(50, c)
        assertEquals(25, p)
        assertEquals(25, f)
        assertEquals(Triple(0, 0, 0), NutritionCalculator.macroRatioPercent(NutritionSummary.ZERO))
    }

    @Test
    fun mfdsRepository_contains100UniqueValidFoodsAndSourceName() {
        val repo = MfdsFoodRepository()
        val all = repo.getAllFoods()
        assertEquals(100, all.size)
        assertEquals(100, all.map { it.id }.distinct().size)
        assertTrue(repo.dataSourceName.contains("식품의약품안전처"))
        assertTrue(all.all { it.kcalPer100g >= 0 && it.carbsPer100g >= 0 && it.proteinPer100g >= 0 && it.fatPer100g >= 0 && it.servingGrams > 0 })
    }

    @Test
    fun mfdsRepository_searchAndCategoryFilterWork() {
        val repo = MfdsFoodRepository()
        val kimchiResults = repo.searchFoods("김치")
        assertTrue(kimchiResults.any { it.name == "배추김치" })
        assertTrue(kimchiResults.any { it.name == "김치찌개" })
        val soupKimchi = repo.searchFoods("김치", "국/찌개류")
        assertEquals(1, soupKimchi.size)
        assertEquals("김치찌개", soupKimchi[0].name)
        assertNotNull(repo.findByName("돈가스(등심)"))
    }
}
