package com.example.fitnessapp

data class CyclingResponse(
    val status: String,
    val message: String?,
    val cycles: List<CyclingRecord>
)
