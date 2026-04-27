package com.mealdecider.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mealdecider.data.local.dao.DishDao
import com.mealdecider.data.local.dao.MealLogDao
import com.mealdecider.data.local.entity.DishEntity
import com.mealdecider.data.local.entity.MealLogEntity

@Database(
    entities = [DishEntity::class, MealLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dishDao(): DishDao
    abstract fun mealLogDao(): MealLogDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meal_decider.db"
                ).build().also { instance = it }
            }
    }
}
