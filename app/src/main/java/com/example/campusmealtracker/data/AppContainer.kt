package com.example.campusmealtracker.data

import android.content.Context

interface AppContainer {
    val foodRepository: FoodNutritionRepository
    val mealRepository: MealRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val foodRepository: FoodNutritionRepository by lazy {
        MfdsFoodRepository()
    }

    override val mealRepository: MealRepository by lazy {
        OfflineMealRepository(MealDatabase.getDatabase(context).mealDao())
    }
}
