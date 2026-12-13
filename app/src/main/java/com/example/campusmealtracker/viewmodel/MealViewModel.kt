package com.example.campusmealtracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campusmealtracker.CampusMealApplication
import com.example.campusmealtracker.data.FoodNutritionRepository
import com.example.campusmealtracker.data.MealRepository
import com.example.campusmealtracker.domain.NutritionCalculator
import com.example.campusmealtracker.model.DailySummary
import com.example.campusmealtracker.model.FoodItem
import com.example.campusmealtracker.model.MealFoodEntry
import com.example.campusmealtracker.model.MealRecord
import com.example.campusmealtracker.model.MealType
import com.example.campusmealtracker.model.MonthlyAnalysis
import com.example.campusmealtracker.model.NutritionSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class MealListUiState(
    val meals: List<MealRecord> = emptyList(),
    val dailySummaries: List<DailySummary> = emptyList(),
    val monthlyAnalysis: MonthlyAnalysis = NutritionCalculator.analyzeRecentMonth(emptyList())
)

data class InputFormState(
    val date: String = LocalDate.now().toString(),
    val time: String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
    val mealType: MealType = MealType.LUNCH,
    val photoUri: String? = null,
    val memo: String = "",
    val searchQuery: String = "",
    val selectedCategory: String = "전체",
    val draftEntries: List<MealFoodEntry> = emptyList()
) {
    val previewNutrition: NutritionSummary
        get() = NutritionCalculator.sumEntries(draftEntries)
}

class MealViewModel(
    private val foodRepository: FoodNutritionRepository,
    private val mealRepository: MealRepository
) : ViewModel() {

    val dataSourceName: String = foodRepository.dataSourceName
    val categories: List<String> = foodRepository.getCategories()

    val listUiState: StateFlow<MealListUiState> = mealRepository.getAllMealsStream()
        .map { meals ->
            MealListUiState(
                meals = meals,
                dailySummaries = NutritionCalculator.groupDailySummaries(meals),
                monthlyAnalysis = NutritionCalculator.analyzeRecentMonth(meals)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MealListUiState()
        )

    private val _inputState = MutableStateFlow(InputFormState())
    val inputState: StateFlow<InputFormState> = _inputState.asStateFlow()

    private val _selectedMeal = MutableStateFlow<MealRecord?>(null)
    val selectedMeal: StateFlow<MealRecord?> = _selectedMeal.asStateFlow()

    fun filteredFoods(): List<FoodItem> {
        val st = _inputState.value
        return foodRepository.searchFoods(st.searchQuery, st.selectedCategory)
    }

    fun updateDate(date: String) {
        _inputState.update { it.copy(date = date) }
    }

    fun updateTime(time: String) {
        _inputState.update { it.copy(time = time) }
    }

    fun updateMealType(mealType: MealType) {
        _inputState.update { it.copy(mealType = mealType) }
    }

    fun updatePhotoUri(uri: String?) {
        _inputState.update { it.copy(photoUri = uri) }
    }

    fun updateMemo(memo: String) {
        _inputState.update { it.copy(memo = memo) }
    }

    fun updateSearchQuery(query: String) {
        _inputState.update { it.copy(searchQuery = query) }
    }

    fun updateCategory(category: String) {
        _inputState.update { it.copy(selectedCategory = category) }
    }

    fun addDraftFood(food: FoodItem, grams: Double) {
        if (grams <= 0.0) return
        val entry = NutritionCalculator.toMealFoodEntry(food, grams)
        _inputState.update { it.copy(draftEntries = it.draftEntries + entry) }
    }

    fun removeDraftFood(index: Int) {
        _inputState.update { st ->
            if (index !in st.draftEntries.indices) st
            else st.copy(draftEntries = st.draftEntries.filterIndexed { i, _ -> i != index })
        }
    }

    fun saveMeal(onSaved: () -> Unit = {}) {
        val st = _inputState.value
        if (st.draftEntries.isEmpty()) return
        val record = MealRecord(
            date = st.date.ifBlank { LocalDate.now().toString() },
            time = st.time.ifBlank { "12:00" },
            mealType = st.mealType,
            photoUri = st.photoUri,
            memo = st.memo.trim(),
            items = st.draftEntries
        )
        viewModelScope.launch {
            mealRepository.addMeal(record)
            _inputState.value = InputFormState(
                date = LocalDate.now().toString(),
                time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                mealType = st.mealType
            )
            onSaved()
        }
    }

    fun deleteMeal(record: MealRecord) {
        viewModelScope.launch {
            mealRepository.deleteMeal(record)
            if (_selectedMeal.value?.id == record.id) {
                _selectedMeal.value = null
            }
        }
    }

    fun selectMeal(record: MealRecord?) {
        _selectedMeal.value = record
    }

    fun seedDemoData() {
        viewModelScope.launch {
            mealRepository.seedDemoMonthData(foodRepository)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusMealApplication
                MealViewModel(
                    foodRepository = app.container.foodRepository,
                    mealRepository = app.container.mealRepository
                )
            }
        }
    }
}
