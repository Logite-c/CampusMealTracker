package com.example.campusmealtracker.data

import com.example.campusmealtracker.domain.NutritionCalculator
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

interface MealRepository {
    fun getAllMealsStream(): Flow<List<MealRecord>>
    suspend fun addMeal(record: MealRecord): Long
    suspend fun deleteMeal(record: MealRecord)
    suspend fun clearAll()
    suspend fun seedDemoMonthData(
        foodRepo: FoodNutritionRepository,
        referenceDate: LocalDate = LocalDate.now()
    )
}

class OfflineMealRepository(private val mealDao: MealDao) : MealRepository {

    override fun getAllMealsStream(): Flow<List<MealRecord>> =
        mealDao.getAllMealsWithItems().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun addMeal(record: MealRecord): Long {
        val mealEntity = MealRecordEntity(
            id = record.id,
            date = record.date,
            time = record.time,
            mealType = record.mealType.name,
            photoUri = record.photoUri,
            memo = record.memo
        )
        val itemEntities = record.items.map { entry ->
            MealItemEntity(
                mealId = 0,
                foodName = entry.foodName,
                grams = entry.grams,
                kcal = entry.kcal,
                carbs = entry.carbs,
                protein = entry.protein,
                fat = entry.fat
            )
        }
        return mealDao.insertMealWithItems(mealEntity, itemEntities)
    }

    override suspend fun deleteMeal(record: MealRecord) {
        mealDao.deleteMeal(
            MealRecordEntity(
                id = record.id,
                date = record.date,
                time = record.time,
                mealType = record.mealType.name,
                photoUri = record.photoUri,
                memo = record.memo
            )
        )
    }

    override suspend fun clearAll() {
        mealDao.deleteAll()
    }

    override suspend fun seedDemoMonthData(
        foodRepo: FoodNutritionRepository,
        referenceDate: LocalDate
    ) {
        fun entry(name: String, grams: Double? = null): MealFoodEntry {
            val f = foodRepo.findByName(name) ?: foodRepo.getAllFoods().first()
            return NutritionCalculator.toMealFoodEntry(f, grams ?: f.servingGrams.toDouble())
        }

        val samples = listOf(
            // 오늘
            MealRecord(
                date = referenceDate.toString(),
                time = "08:20",
                mealType = MealType.BREAKFAST,
                memo = "아침 간편식",
                items = listOf(entry("토스트(길거리)"), entry("흰우유"))
            ),
            MealRecord(
                date = referenceDate.toString(),
                time = "12:15",
                mealType = MealType.LUNCH,
                memo = "학생식당 백반",
                items = listOf(entry("쌀밥(백미밥)"), entry("김치찌개"), entry("제육볶음"), entry("배추김치"))
            ),
            MealRecord(
                date = referenceDate.toString(),
                time = "15:30",
                mealType = MealType.SNACK,
                memo = "오후 카페",
                items = listOf(entry("카페라떼"), entry("바나나"))
            ),
            // 1일 전
            MealRecord(
                date = referenceDate.minusDays(1).toString(),
                time = "12:30",
                mealType = MealType.LUNCH,
                memo = "돈가스 정식",
                items = listOf(entry("쌀밥(백미밥)"), entry("돈가스(등심)"), entry("양배추샐러드"), entry("우동", 180.0))
            ),
            MealRecord(
                date = referenceDate.minusDays(1).toString(),
                time = "18:40",
                mealType = MealType.DINNER,
                memo = "저녁 학식",
                items = listOf(entry("잡곡밥"), entry("된장찌개"), entry("고등어구이"), entry("콩나물무침"))
            ),
            // 3일 전
            MealRecord(
                date = referenceDate.minusDays(3).toString(),
                time = "08:45",
                mealType = MealType.BREAKFAST,
                memo = "천원의 아침밥",
                items = listOf(entry("쌀밥(백미밥)"), entry("미역국"), entry("계란말이"), entry("배추김치"))
            ),
            MealRecord(
                date = referenceDate.minusDays(3).toString(),
                time = "19:10",
                mealType = MealType.DINNER,
                memo = "분식 저녁",
                items = listOf(entry("참치김밥"), entry("떡볶이", 150.0))
            ),
            // 7일 전
            MealRecord(
                date = referenceDate.minusDays(7).toString(),
                time = "12:20",
                mealType = MealType.LUNCH,
                memo = "중식 덮밥",
                items = listOf(entry("제육덮밥"), entry("콩나물국", 200.0), entry("깍두기"))
            ),
            MealRecord(
                date = referenceDate.minusDays(7).toString(),
                time = "16:10",
                mealType = MealType.SNACK,
                memo = "운동 후 간식",
                items = listOf(entry("단백질쉐이크(RTD)"), entry("아몬드(볶은것)"))
            ),
            // 15일 전
            MealRecord(
                date = referenceDate.minusDays(15).toString(),
                time = "18:20",
                mealType = MealType.DINNER,
                memo = "든든한 저녁",
                items = listOf(entry("현미밥"), entry("순두부찌개"), entry("소불고기"), entry("시금치나물"))
            )
        )
        for (s in samples) {
            addMeal(s)
        }
    }

    private fun MealWithItems.toDomain(): MealRecord {
        val type = runCatching { MealType.valueOf(meal.mealType) }.getOrDefault(MealType.LUNCH)
        return MealRecord(
            id = meal.id,
            date = meal.date,
            time = meal.time,
            mealType = type,
            photoUri = meal.photoUri,
            memo = meal.memo,
            items = items.map {
                MealFoodEntry(
                    foodName = it.foodName,
                    grams = it.grams,
                    kcal = it.kcal,
                    carbs = it.carbs,
                    protein = it.protein,
                    fat = it.fat
                )
            }
        )
    }
}
