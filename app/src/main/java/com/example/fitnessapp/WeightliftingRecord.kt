package com.example.fitnessapp

data class WeightliftingRecord(
    val id: Int=0,
    val user_id: Int,
    val duration_min: Int,
    val sets: Int,
    val reps: Int,
    val weight_kg: Double,
    val calorie_burned_kcal: Double,
    val recorded_at: String
)
