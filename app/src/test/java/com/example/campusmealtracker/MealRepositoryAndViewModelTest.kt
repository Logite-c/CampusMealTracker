package com.example.campusmealtracker

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.campusmealtracker.data.MealDatabase
import com.example.campusmealtracker.data.MfdsFoodRepository
import com.example.campusmealtracker.data.OfflineMealRepository
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.viewmodel.MealViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class MealRepositoryAndViewModelTest {

    private lateinit var db: MealDatabase
    private lateinit var mealRepo: OfflineMealRepository
    private val foodRepo = MfdsFoodRepository()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MealDatabase::class.java)
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .allowMainThreadQueries()
            .build()
        mealRepo = OfflineMealRepository(db.mealDao())
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun roomInsertAndFlow_returnsSavedMealWithItems() = runTest {
        val record = MealRecord(
            date = "2026-12-13",
            time = "12:10",
            mealType = MealType.LUNCH,
            memo = "학식",
            items = listOf(
                MealFoodEntry("쌀밥(백미밥)", 210.0, 300.3, 65.94, 5.46, 0.63),
                MealFoodEntry("김치찌개", 350.0, 238.0, 13.3, 16.1, 13.3)
            )
        )
        mealRepo.addMeal(record)
        val list = mealRepo.getAllMealsStream().first()
        assertEquals(1, list.size)
        assertEquals(2, list[0].items.size)
        assertEquals(538.3, list[0].totalNutrition.kcal, 0.01)
    }

    @Test
    fun roomDeleteMeal_cascadesAndRemovesRecord() = runTest {
        val id = mealRepo.addMeal(
            MealRecord(
                date = "2026-12-13",
                time = "18:00",
                mealType = MealType.DINNER,
                items = listOf(MealFoodEntry("비빔밥", 400.0, 568.0, 89.6, 20.8, 13.6))
            )
        )
        val saved = mealRepo.getAllMealsStream().first().first { it.id == id }
        mealRepo.deleteMeal(saved)
        val after = mealRepo.getAllMealsStream().first()
        assertTrue(after.isEmpty())
    }

    @Test
    fun viewModel_addAndRemoveDraftFood_updatesPreviewNutritionInRealTime() = runTest {
        val vm = MealViewModel(foodRepo, mealRepo)
        val rice = foodRepo.findByName("쌀밥(백미밥)")!!
        val egg = foodRepo.findByName("삶은계란")!!

        vm.addDraftFood(rice, 210.0)
        assertEquals(300.3, vm.inputState.value.previewNutrition.kcal, 0.01)

        vm.addDraftFood(egg, 100.0)
        assertEquals(455.3, vm.inputState.value.previewNutrition.kcal, 0.01)

        vm.removeDraftFood(0)
        assertEquals(155.0, vm.inputState.value.previewNutrition.kcal, 0.01)
    }

    @Test
    fun viewModel_saveMeal_persistsAndResetsDraftEntries() = runTest {
        val vm = MealViewModel(foodRepo, mealRepo)
        val job = launch { vm.listUiState.collect {} }

        val food = foodRepo.findByName("돈가스(등심)")!!
        vm.updateMealType(MealType.LUNCH)
        vm.addDraftFood(food, 180.0)
        vm.saveMeal()
        advanceUntilIdle()

        assertTrue(vm.inputState.value.draftEntries.isEmpty())
        assertEquals(1, vm.listUiState.value.meals.size)
        assertEquals(MealType.LUNCH, vm.listUiState.value.meals[0].mealType)
        job.cancel()
    }

    @Test
    fun viewModel_updatesDailySummariesAndMonthlyAnalysisReactively() = runTest {
        val vm = MealViewModel(foodRepo, mealRepo)
        val job = launch { vm.listUiState.collect {} }

        val rice = foodRepo.findByName("쌀밥(백미밥)")!!
        vm.updateMealType(MealType.BREAKFAST)
        vm.addDraftFood(rice, 200.0)
        vm.saveMeal()
        advanceUntilIdle()

        assertEquals(1, vm.listUiState.value.dailySummaries.size)
        assertEquals(286.0, vm.listUiState.value.monthlyAnalysis.totalKcal, 0.01)
        assertEquals(286.0, vm.listUiState.value.monthlyAnalysis.byMealType[MealType.BREAKFAST]!!.kcal, 0.01)
        job.cancel()
    }

    @Test
    fun seedDemoMonthData_populatesMultipleMealTypesAndDays() = runTest {
        mealRepo.seedDemoMonthData(foodRepo)
        val meals = mealRepo.getAllMealsStream().first()
        assertTrue(meals.size >= 8)
        val types = meals.map { it.mealType }.toSet()
        assertEquals(setOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SNACK), types)
    }
}
