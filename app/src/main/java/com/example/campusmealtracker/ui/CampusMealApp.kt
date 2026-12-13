package com.example.campusmealtracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusmealtracker.viewmodel.MealViewModel

private enum class AppTab(val label: String, val icon: ImageVector, val testTag: String) {
    LIST("식사 목록", Icons.Default.ListAlt, "tab_list"),
    ADD("음식 입력", Icons.Default.AddCircle, "tab_add"),
    ANALYSIS("식사 분석", Icons.Default.BarChart, "tab_analysis")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusMealApp(
    viewModel: MealViewModel = viewModel(factory = MealViewModel.Factory)
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val listUiState by viewModel.listUiState.collectAsStateWithLifecycle()
    val inputState by viewModel.inputState.collectAsStateWithLifecycle()
    val selectedMeal by viewModel.selectedMeal.collectAsStateWithLifecycle()

    val filteredFoods = remember(
        inputState.searchQuery,
        inputState.selectedCategory
    ) {
        viewModel.filteredFoods()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "캠퍼스 식단 관리",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.seedDemoData() },
                        modifier = Modifier.testTag("seed_demo_button")
                    ) {
                        Text("데모 채우기")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEachIndexed { idx, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == idx,
                        onClick = { selectedTabIndex = idx },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        when (AppTab.entries[selectedTabIndex]) {
            AppTab.LIST -> MealListScreen(
                uiState = listUiState,
                dataSourceName = viewModel.dataSourceName,
                onMealClick = { viewModel.selectMeal(it) },
                onAddClick = { selectedTabIndex = AppTab.ADD.ordinal },
                onSeedDemoClick = { viewModel.seedDemoData() },
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.ADD -> AddMealScreen(
                inputState = inputState,
                categories = viewModel.categories,
                filteredFoods = filteredFoods,
                dataSourceName = viewModel.dataSourceName,
                onDateChange = viewModel::updateDate,
                onTimeChange = viewModel::updateTime,
                onMealTypeChange = viewModel::updateMealType,
                onPhotoSelected = viewModel::updatePhotoUri,
                onMemoChange = viewModel::updateMemo,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onCategoryChange = viewModel::updateCategory,
                onAddFood = viewModel::addDraftFood,
                onRemoveFood = viewModel::removeDraftFood,
                onSaveMeal = {
                    viewModel.saveMeal {
                        selectedTabIndex = AppTab.LIST.ordinal
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.ANALYSIS -> AnalysisScreen(
                analysis = listUiState.monthlyAnalysis,
                dataSourceName = viewModel.dataSourceName,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    selectedMeal?.let { meal ->
        MealDetailDialog(
            meal = meal,
            onDismiss = { viewModel.selectMeal(null) },
            onDelete = { viewModel.deleteMeal(it) }
        )
    }
}
