package com.mealdecider.data.local.dao

import androidx.room.*
import com.mealdecider.data.local.entity.MealLogEntity

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs WHERE date = :date AND mealType = :mealType LIMIT 1")
    suspend fun getLogForDay(date: Long, mealType: String): MealLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE date = :date AND mealType = :mealType")
    suspend fun deleteLogForDay(date: Long, mealType: String)
}
