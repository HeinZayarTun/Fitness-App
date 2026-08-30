package com.example.fitnessapp

data class TargetResponse(
    val status: String,
    val message: String?,
    val targets: List<Target>
)
