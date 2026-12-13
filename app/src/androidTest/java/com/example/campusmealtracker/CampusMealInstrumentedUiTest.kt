package com.example.campusmealtracker

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campusmealtracker.data.MealDatabase
import com.example.campusmealtracker.data.MfdsFoodRepository
import com.example.campusmealtracker.data.OfflineMealRepository
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.ui.CampusMealApp
import com.example.campusmealtracker.ui.theme.CampusMealTheme
import com.example.campusmealtracker.viewmodel.MealViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CampusMealInstrumentedUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: MealDatabase
    private lateinit var mealRepo: OfflineMealRepository
    private val foodRepo = MfdsFoodRepository()

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MealDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        mealRepo = OfflineMealRepository(db.mealDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun inputTab_addingFoodUpdatesRealTimePreview() {
        val vm = MealViewModel(foodRepo, mealRepo)
        composeRule.setContent {
            CampusMealTheme {
                CampusMealApp(viewModel = vm)
            }
        }
        composeRule.onNodeWithTag("tab_add").performClick()
        composeRule.onNodeWithTag("add_meal_screen").performScrollToNode(hasTestTag("food_item_1"))
        composeRule.onNodeWithTag("quick_add_food_1").performClick()
        composeRule.onNodeWithTag("add_meal_screen").performScrollToNode(hasTestTag("nutrition_preview_card"))
        composeRule.onNodeWithTag("preview_kcal_text").assertTextContains("300 kcal")
    }

    @Test
    fun analysisTab_displaysMonthlyAndMealTypeCards() {
        val vm = MealViewModel(foodRepo, mealRepo)
        composeRule.setContent {
            CampusMealTheme {
                CampusMealApp(viewModel = vm)
            }
        }
        composeRule.onNodeWithTag("tab_analysis").performClick()
        composeRule.onNodeWithTag("monthly_total_card").assertIsDisplayed()
        MealType.entries.forEach { type ->
            composeRule.onNodeWithTag("analysis_screen")
                .performScrollToNode(hasTestTag("meal_type_card_${type.name}"))
            composeRule.onNodeWithTag("meal_type_card_${type.name}").assertIsDisplayed()
        }
    }
}
