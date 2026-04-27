package com.mealdecider.data.local.dao

import androidx.room.*
import com.mealdecider.data.local.entity.DishEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DishDao {
    @Query("SELECT * FROM dishes ORDER BY preference DESC, name ASC")
    fun getAllDishes(): Flow<List<DishEntity>>

    @Query("SELECT * FROM dishes WHERE category = :category ORDER BY preference DESC, name ASC")
    fun getDishesByCategory(category: String): Flow<List<DishEntity>>

    @Query("SELECT * FROM dishes WHERE category = :category ORDER BY preference DESC, name ASC")
    suspend fun getDishesByCategoryOnce(category: String): List<DishEntity>

    @Query("SELECT * FROM dishes WHERE id = :id")
    suspend fun getDishById(id: Long): DishEntity?

    @Query("SELECT * FROM dishes WHERE name LIKE '%' || :query || '%' LIMIT 10")
    suspend fun searchDishes(query: String): List<DishEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: DishEntity): Long

    @Update
    suspend fun updateDish(dish: DishEntity)

    @Delete
    suspend fun deleteDish(dish: DishEntity)

    @Query("UPDATE dishes SET lastEatenDate = :date WHERE id = :id")
    suspend fun updateLastEatenDate(id: Long, date: Long)

    @Query("UPDATE dishes SET isHidden = :isHidden WHERE id = :id")
    suspend fun setHidden(id: Long, isHidden: Boolean)

    @Query("SELECT COUNT(*) FROM dishes WHERE isHidden = 0")
    suspend fun countVisibleDishes(): Int
}
