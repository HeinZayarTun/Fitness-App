package com.example.fitnessapp

data class ProgressData(
    val targetCalories: Double,
    val burnedCalories: Double,
    val percent: Int,
    val startDate: String,
    val endDate: String
)