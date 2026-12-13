package com.example.campusmealtracker

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.campusmealtracker.data.MealDatabase
import com.example.campusmealtracker.data.MfdsFoodRepository
import com.example.campusmealtracker.data.OfflineMealRepository
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.ui.CampusMealApp
import com.example.campusmealtracker.ui.theme.CampusMealTheme
import com.example.campusmealtracker.viewmodel.MealViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class CampusMealUiTest {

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
    fun inputTab_addingFoodUpdatesRealTimePreviewKcal() {
        val vm = MealViewModel(foodRepo, mealRepo)
        composeRule.setContent {
            CampusMealTheme {
                CampusMealApp(viewModel = vm)
            }
        }

        composeRule.onNodeWithTag("tab_add").performClick()
        composeRule.onNodeWithTag("preview_kcal_text").assertTextContains("0 kcal")
        composeRule.onNodeWithTag("add_meal_screen").performScrollToNode(hasTestTag("food_item_1"))
        composeRule.onNodeWithTag("quick_add_food_1").performClick()
        // 쌀밥 210g = 300.3 -> 300 kcal
        composeRule.onNodeWithTag("add_meal_screen").performScrollToNode(hasTestTag("nutrition_preview_card"))
        composeRule.onNodeWithTag("preview_kcal_text").assertTextContains("300 kcal")
    }

    @Test
    fun mealListTab_displaysDailySummaryAndOpensDetailOnTap() {
        val today = LocalDate.now().toString()
        val insertedId = runBlocking {
            mealRepo.addMeal(
                MealRecord(
                    date = today,
                    time = "12:15",
                    mealType = MealType.LUNCH,
                    memo = "학생식당 돈가스",
                    items = listOf(MealFoodEntry("돈가스(등심)", 180.0, 482.4, 29.7, 25.56, 28.8))
                )
            )
        }
        val vm = MealViewModel(foodRepo, mealRepo)
        composeRule.setContent {
            CampusMealTheme {
                CampusMealApp(viewModel = vm)
            }
        }

        composeRule.onNodeWithTag("daily_summary_$today").assertIsDisplayed()
        composeRule.onNodeWithTag("meal_card_$insertedId").performClick()
        composeRule.onNodeWithTag("meal_detail_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("음식 및 반찬 상세").assertIsDisplayed()
    }

    @Test
    fun analysisTab_displaysMonthlyTotalAndAllFourMealTypes() {
        val today = LocalDate.now().toString()
        runBlocking {
            mealRepo.addMeal(
                MealRecord(
                    date = today,
                    time = "12:00",
                    mealType = MealType.LUNCH,
                    items = listOf(MealFoodEntry("비빔밥", 400.0, 568.0, 89.6, 20.8, 13.6))
                )
            )
        }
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

    @Test
    fun dataSourceBanner_showsMfdsAttributionInUi() {
        val vm = MealViewModel(foodRepo, mealRepo)
        composeRule.setContent {
            CampusMealTheme {
                CampusMealApp(viewModel = vm)
            }
        }
        composeRule.onNodeWithTag("data_source_banner").assertIsDisplayed()
        composeRule.onNodeWithText("식품의약품안전처", substring = true).assertIsDisplayed()
    }
}
