package com.mealdecider.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mealdecider.domain.model.Dish
import com.mealdecider.domain.model.MealType

@Entity(tableName = "dishes")
data class DishEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,       // MealType.name
    val preference: Int,        // 1–5
    val lastEatenDate: Long?,   // epoch ms, null = never
    val isHidden: Boolean = false
) {
    fun toDomain() = Dish(
        id = id,
        name = name,
        category = MealType.fromName(category),
        preference = preference,
        lastEatenDate = lastEatenDate,
        isHidden = isHidden
    )
}

fun Dish.toEntity() = DishEntity(
    id = id,
    name = name,
    category = category.name,
    preference = preference,
    lastEatenDate = lastEatenDate,
    isHidden = isHidden
)
