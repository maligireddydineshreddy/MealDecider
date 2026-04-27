package com.mealdecider.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mealdecider.domain.model.MealLog
import com.mealdecider.domain.model.MealType

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,         // start-of-day epoch ms
    val mealType: String,   // MealType.name
    val dishId: Long
) {
    fun toDomain() = MealLog(
        id = id,
        date = date,
        mealType = MealType.fromName(mealType),
        dishId = dishId
    )
}

fun MealLog.toEntity() = MealLogEntity(
    id = id,
    date = date,
    mealType = mealType.name,
    dishId = dishId
)
