package com.mealdecider.domain.model

data class Dish(
    val id: Long = 0,
    val name: String,
    val category: MealType,
    val preference: Int,       // 1–5
    val lastEatenDate: Long?,  // epoch ms, null = never
    val isHidden: Boolean = false
) {
    val preferenceEmoji: String get() = when (preference) {
        1 -> "😐"
        2 -> "🙂"
        3 -> "😊"
        4 -> "😋"
        else -> "😍"
    }

    val preferenceLabel: String get() = when (preference) {
        1 -> "Rarely"
        2 -> "Okay"
        3 -> "Good"
        4 -> "Like it"
        else -> "Love it"
    }
}
