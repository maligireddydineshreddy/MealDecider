package com.mealdecider.domain.usecase

import com.mealdecider.data.repository.DishRepository
import com.mealdecider.data.repository.MealLogRepository
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import kotlin.random.Random

class SuggestDishUseCase(
    private val dishRepository: DishRepository,
    @Suppress("UnusedPrivateProperty")
    private val mealLogRepository: MealLogRepository
) {
    suspend operator fun invoke(
        mealType: MealType,
        repetitionDays: Int,
        excludeId: Long? = null
    ): SuggestionResult {
        val allDishes = dishRepository.getDishesByCategory(mealType, once = true)

        if (allDishes.isEmpty()) return SuggestionResult.NoDishe

        val now = System.currentTimeMillis()
        val cutoffMs = repetitionDays * 24L * 60 * 60 * 1000

        val eligible = allDishes.filter { dish ->
            !dish.isHidden &&
            dish.id != excludeId &&
            (dish.lastEatenDate == null || (now - dish.lastEatenDate) >= cutoffMs)
        }

        if (eligible.isEmpty()) {
            // All dishes are in cooldown — fall back to non-hidden only
            val fallback = allDishes.filter { d -> !d.isHidden && d.id != excludeId }
            if (fallback.isEmpty()) return SuggestionResult.AllHidden
            return SuggestionResult.Success(weightedRandom(fallback), isFallback = true)
        }

        return SuggestionResult.Success(weightedRandom(eligible), isFallback = false)
    }

    private fun weightedRandom(dishes: List<Dish>): Dish {
        val totalWeight = dishes.sumOf { it.preference }
        var pick = Random.nextInt(1, totalWeight + 1)
        for (dish in dishes) {
            pick -= dish.preference
            if (pick <= 0) return dish
        }
        return dishes.last()
    }
}

sealed class SuggestionResult {
    data class Success(val dish: Dish, val isFallback: Boolean) : SuggestionResult()
    object NoDishe : SuggestionResult()
    object AllHidden : SuggestionResult()
}
