package com.mealdecider.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mealdecider.data.repository.DishRepository
import com.mealdecider.data.repository.MealLogRepository
import com.mealdecider.data.repository.SettingsRepository
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import com.mealdecider.domain.usecase.SuggestDishUseCase
import com.mealdecider.domain.usecase.SuggestionResult
import com.mealdecider.util.MealTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val currentMealType: MealType = MealTimeUtil.getCurrentMealType(),
    val suggestedDish: Dish? = null,
    val isTodaysChoice: Boolean = false,
    val isLoading: Boolean = false,
    val isFallback: Boolean = false,
    val noDisheAdded: Boolean = false,
    val allHidden: Boolean = false,
    val cookSuccess: Boolean = false,
    val showSuggestion: Boolean = false
)

class HomeViewModel(
    private val dishRepository: DishRepository,
    private val mealLogRepository: MealLogRepository,
    private val settingsRepository: SettingsRepository,
    private val suggestDishUseCase: SuggestDishUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        checkTodaysChoice()
    }

    fun setMealType(mealType: MealType) {
        _uiState.update { it.copy(currentMealType = mealType, suggestedDish = null, showSuggestion = false, cookSuccess = false) }
        checkTodaysChoice()
    }

    private fun checkTodaysChoice() {
        viewModelScope.launch {
            val mealType = _uiState.value.currentMealType
            val log = mealLogRepository.getTodayLog(mealType)
            if (log != null) {
                val dish = dishRepository.getDishById(log.dishId)
                _uiState.update {
                    it.copy(
                        suggestedDish = dish,
                        isTodaysChoice = true,
                        showSuggestion = dish != null
                    )
                }
            } else {
                _uiState.update { it.copy(isTodaysChoice = false, showSuggestion = false, suggestedDish = null) }
            }
        }
    }

    fun getSuggestion() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, cookSuccess = false) }
            val settings = settingsRepository.getSettings()
            val currentDishId = _uiState.value.suggestedDish?.id
            val result = suggestDishUseCase(
                mealType = _uiState.value.currentMealType,
                repetitionDays = settings.repetitionDays,
                excludeId = currentDishId
            )
            _uiState.update { state ->
                when (result) {
                    is SuggestionResult.Success -> state.copy(
                        suggestedDish = result.dish,
                        isFallback = result.isFallback,
                        showSuggestion = true,
                        isLoading = false,
                        noDisheAdded = false,
                        allHidden = false,
                        isTodaysChoice = false
                    )
                    is SuggestionResult.NoDishe -> state.copy(
                        isLoading = false,
                        noDisheAdded = true,
                        showSuggestion = false
                    )
                    is SuggestionResult.AllHidden -> state.copy(
                        isLoading = false,
                        allHidden = true,
                        showSuggestion = false
                    )
                }
            }
        }
    }

    fun cookThis() {
        viewModelScope.launch {
            val dish = _uiState.value.suggestedDish ?: return@launch
            dishRepository.updateLastEatenDate(dish.id, System.currentTimeMillis())
            mealLogRepository.logMeal(_uiState.value.currentMealType, dish.id)
            _uiState.update { it.copy(isTodaysChoice = true, cookSuccess = true) }
        }
    }

    fun shuffle() = getSuggestion()

    fun dismissCookSuccess() {
        _uiState.update { it.copy(cookSuccess = false) }
    }

    class Factory(
        private val dishRepo: DishRepository,
        private val logRepo: MealLogRepository,
        private val settingsRepo: SettingsRepository,
        private val useCase: SuggestDishUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(dishRepo, logRepo, settingsRepo, useCase) as T
    }
}
