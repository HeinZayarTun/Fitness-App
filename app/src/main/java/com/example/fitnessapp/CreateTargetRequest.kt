package com.example.fitnessapp

data class CreateTargetRequest(
    val user_id: Int,
    val target_kcal_burned: Double,
    val start_date: String,
    val end_date: String
)
