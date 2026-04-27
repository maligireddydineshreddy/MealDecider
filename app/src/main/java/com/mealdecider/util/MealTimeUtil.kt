package com.mealdecider.util

import com.mealdecider.domain.model.MealType
import java.util.Calendar

object MealTimeUtil {
    fun getCurrentMealType(): MealType {
        val cal = Calendar.getInstance()
        val totalMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return when {
            totalMinutes in (3 * 60)..(11 * 60 + 29) -> MealType.BREAKFAST
            totalMinutes in (11 * 60 + 30)..(15 * 60 + 59) -> MealType.LUNCH
            else -> MealType.DINNER // 4 PM – 3 AM
        }
    }

    fun startOfDay(epochMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun daysBetween(fromMs: Long, toMs: Long): Long =
        (toMs - fromMs) / (24L * 60 * 60 * 1000)
}
