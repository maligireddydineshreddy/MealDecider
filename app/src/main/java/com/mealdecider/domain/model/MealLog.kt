package com.mealdecider.domain.model

data class MealLog(
    val id: Long = 0,
    val date: Long,       // start-of-day epoch ms
    val mealType: MealType,
    val dishId: Long
)
