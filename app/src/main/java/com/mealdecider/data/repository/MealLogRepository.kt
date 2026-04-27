package com.mealdecider.data.repository

import com.mealdecider.data.local.dao.MealLogDao
import com.mealdecider.data.local.entity.MealLogEntity
import com.mealdecider.domain.model.MealLog
import com.mealdecider.domain.model.MealType
import com.mealdecider.util.MealTimeUtil

class MealLogRepository(private val dao: MealLogDao) {

    suspend fun getTodayLog(mealType: MealType): MealLog? {
        val today = MealTimeUtil.startOfDay()
        return dao.getLogForDay(today, mealType.name)?.toDomain()
    }

    suspend fun logMeal(mealType: MealType, dishId: Long) {
        val today = MealTimeUtil.startOfDay()
        dao.insertLog(
            MealLogEntity(
                date = today,
                mealType = mealType.name,
                dishId = dishId
            )
        )
    }

    suspend fun hasLogForToday(mealType: MealType): Boolean =
        getTodayLog(mealType) != null
}
