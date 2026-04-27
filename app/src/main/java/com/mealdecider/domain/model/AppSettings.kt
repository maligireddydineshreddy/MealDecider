package com.mealdecider.domain.model

data class AppSettings(
    val repetitionDays: Int = 3,
    val breakfastEnabled: Boolean = true,
    val breakfastHour: Int = 6,
    val breakfastMinute: Int = 0,
    val lunchEnabled: Boolean = true,
    val lunchHour: Int = 12,
    val lunchMinute: Int = 0,
    val dinnerEnabled: Boolean = true,
    val dinnerHour: Int = 18,
    val dinnerMinute: Int = 30,
    val onboardingCompleted: Boolean = false
)
