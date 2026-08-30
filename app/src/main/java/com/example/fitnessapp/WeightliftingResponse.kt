package com.example.fitnessapp

data class WeightliftingResponse(
    val status: String,
    val message: String?,
    val lifts: List<WeightliftingRecord>
)
