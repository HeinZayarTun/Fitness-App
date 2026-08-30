package com.example.fitnessapp

data class RunningRecord(
    val id: Int=0,
    val user_id: Int,
    val distance_km: Double,
    val duration_min: Int,
    val calorie_burned_kcal: Double,
    val recorded_at: String
)
