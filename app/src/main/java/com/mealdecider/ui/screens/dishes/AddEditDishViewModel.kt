package com.mealdecider.ui.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mealdecider.data.repository.DishRepository
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditUiState(
    val dishId: Long = 0,
    val name: String = "",
    val category: MealType = MealType.BREAKFAST,
    val preference: Int = 3,
    val isHidden: Boolean = false,
    val nameSuggestions: List<String> = emptyList(),
    val showDuplicateWarning: Boolean = false,
    val duplicateMessage: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val isEditMode: Boolean = false,
    val nameError: String? = null
)

class AddEditDishViewModel(private val dishRepository: DishRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    fun loadDish(dishId: Long) {
        viewModelScope.launch {
            val dish = dishRepository.getDishById(dishId) ?: return@launch
            _uiState.update {
                it.copy(
                    dishId = dish.id,
                    name = dish.name,
                    category = dish.category,
                    preference = dish.preference,
                    isHidden = dish.isHidden,
                    isEditMode = true
                )
            }
        }
    }

    fun setName(name: String) {
        _uiState.update { it.copy(name = name, nameError = null, showDuplicateWarning = false) }
        if (name.length >= 2) fetchSuggestions(name)
        else _uiState.update { it.copy(nameSuggestions = emptyList()) }
    }

    fun setCategory(mealType: MealType) {
        _uiState.update { it.copy(category = mealType) }
    }

    fun setPreference(value: Int) {
        _uiState.update { it.copy(preference = value) }
    }

    fun dismissSuggestions() {
        _uiState.update { it.copy(nameSuggestions = emptyList()) }
    }

    fun selectSuggestion(name: String) {
        _uiState.update { it.copy(name = name, nameSuggestions = emptyList()) }
    }

    fun dismissDuplicateWarning() {
        _uiState.update { it.copy(showDuplicateWarning = false) }
    }

    fun save(forceAdd: Boolean = false) {
        val state = _uiState.value
        val trimmed = state.name.trim()

        if (trimmed.isBlank()) {
            _uiState.update { it.copy(nameError = "Dish name cannot be empty") }
            return
        }

        viewModelScope.launch {
            if (!forceAdd && !state.isEditMode) {
                val isDuplicate = dishRepository.isDuplicate(trimmed)
                if (isDuplicate) {
                    _uiState.update {
                        it.copy(
                            showDuplicateWarning = true,
                            duplicateMessage = "\"$trimmed\" already exists. Add anyway as a different dish?"
                        )
                    }
                    return@launch
                }
            }

            _uiState.update { it.copy(isSaving = true, showDuplicateWarning = false) }

            val dish = Dish(
                id = state.dishId,
                name = trimmed,
                category = state.category,
                preference = state.preference,
                lastEatenDate = null,
                isHidden = state.isHidden
            )

            if (state.isEditMode) {
                dishRepository.updateDish(dish)
            } else {
                dishRepository.insertDish(dish)
            }

            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }

    private fun fetchSuggestions(query: String) {
        viewModelScope.launch {
            val results = dishRepository.searchDishes(query)
                .map { it.name }
                .filter { it.lowercase() != query.lowercase() }
                .take(5)
            _uiState.update { it.copy(nameSuggestions = results) }
        }
    }

    class Factory(private val repo: DishRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AddEditDishViewModel(repo) as T
    }
}
