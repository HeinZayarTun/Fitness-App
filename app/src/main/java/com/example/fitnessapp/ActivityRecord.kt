package com.example.fitnessapp

data class ActivityRecord(
    val id: Int,
    val type: String,  // "running", "cycling", or "weightlifting"
    val title: String,
    val details: String,
    val calories: Double,
    val recordedAt: String
)
