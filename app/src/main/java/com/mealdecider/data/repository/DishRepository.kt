package com.mealdecider.data.repository

import com.mealdecider.data.local.dao.DishDao
import com.mealdecider.data.local.entity.toEntity
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DishRepository(private val dao: DishDao) {

    fun getAllDishes(): Flow<List<Dish>> =
        dao.getAllDishes().map { list -> list.map { it.toDomain() } }

    fun getDishesByCategory(mealType: MealType): Flow<List<Dish>> =
        dao.getDishesByCategory(mealType.name).map { list -> list.map { it.toDomain() } }

    suspend fun getDishesByCategory(mealType: MealType, once: Boolean): List<Dish> =
        dao.getDishesByCategoryOnce(mealType.name).map { it.toDomain() }

    suspend fun getDishById(id: Long): Dish? =
        dao.getDishById(id)?.toDomain()

    suspend fun searchDishes(query: String): List<Dish> =
        dao.searchDishes(query).map { it.toDomain() }

    suspend fun insertDish(dish: Dish): Long =
        dao.insertDish(dish.toEntity())

    suspend fun updateDish(dish: Dish) =
        dao.updateDish(dish.toEntity())

    suspend fun deleteDish(dish: Dish) =
        dao.deleteDish(dish.toEntity())

    suspend fun updateLastEatenDate(id: Long, date: Long) =
        dao.updateLastEatenDate(id, date)

    suspend fun setHidden(id: Long, isHidden: Boolean) =
        dao.setHidden(id, isHidden)

    suspend fun countVisibleDishes(): Int =
        dao.countVisibleDishes()

    suspend fun isDuplicate(name: String): Boolean {
        val results = dao.searchDishes(name)
        return results.any { it.name.trim().equals(name.trim(), ignoreCase = true) }
    }
}
