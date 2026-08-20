package com.arex.lapline.model

data class DayTotals(
    val date: String = "",
    val calories: Int = 0,
    val minutes: Int = 0,
    val steps: Int = 0,
    val count: Int = 0
)

data class WeekSummary(
    val perDay: List<DayTotals> = emptyList(),
    val totalCalories: Int = 0,
    val totalMinutes: Int = 0,
    val totalSteps: Int = 0,
    val totalWorkouts: Int = 0
)
