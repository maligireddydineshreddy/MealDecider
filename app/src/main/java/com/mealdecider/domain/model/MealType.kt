package com.mealdecider.domain.model

enum class MealType(
    val displayName: String,
    val emoji: String,
    val notificationTitle: String,
    val notificationRequestCode: Int
) {
    BREAKFAST("Breakfast", "☀️", "What's for breakfast?", 1001),
    LUNCH("Lunch", "🌞", "What's for lunch?", 1002),
    DINNER("Dinner", "🌙", "What's for dinner?", 1003);

    companion object {
        fun fromName(name: String): MealType =
            entries.firstOrNull { it.name == name } ?: BREAKFAST
    }
}
