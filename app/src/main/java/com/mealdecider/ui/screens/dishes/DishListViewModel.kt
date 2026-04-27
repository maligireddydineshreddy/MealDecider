package com.mealdecider.ui.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mealdecider.data.repository.DishRepository
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DishListUiState(
    val dishes: List<Dish> = emptyList(),
    val filterCategory: MealType? = null,
    val showHidden: Boolean = false,
    val dishToDelete: Dish? = null,
    val isLoading: Boolean = true
)

class DishListViewModel(private val dishRepository: DishRepository) : ViewModel() {

    private val _filter = MutableStateFlow<MealType?>(null)
    private val _showHidden = MutableStateFlow(false)
    private val _dishToDelete = MutableStateFlow<Dish?>(null)

    val uiState: StateFlow<DishListUiState> = combine(
        dishRepository.getAllDishes(),
        _filter,
        _showHidden,
        _dishToDelete
    ) { dishes, filter, showHidden, toDelete ->
        val filtered = dishes
            .filter { filter == null || it.category == filter }
            .filter { showHidden || !it.isHidden }
            .sortedWith(compareByDescending<Dish> { it.preference }.thenBy { it.name })
        DishListUiState(
            dishes = filtered,
            filterCategory = filter,
            showHidden = showHidden,
            dishToDelete = toDelete,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DishListUiState())

    fun setFilter(mealType: MealType?) {
        _filter.value = mealType
    }

    fun toggleShowHidden() {
        _showHidden.value = !_showHidden.value
    }

    fun requestDelete(dish: Dish) {
        _dishToDelete.value = dish
    }

    fun cancelDelete() {
        _dishToDelete.value = null
    }

    fun confirmDelete() {
        viewModelScope.launch {
            _dishToDelete.value?.let { dishRepository.deleteDish(it) }
            _dishToDelete.value = null
        }
    }

    fun toggleHidden(dish: Dish) {
        viewModelScope.launch {
            dishRepository.setHidden(dish.id, !dish.isHidden)
        }
    }

    class Factory(private val repo: DishRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DishListViewModel(repo) as T
    }
}
