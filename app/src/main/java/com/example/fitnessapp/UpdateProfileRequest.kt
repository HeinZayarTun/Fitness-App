package com.example.fitnessapp

data class UpdateProfileRequest(
    val email: String,
    val current_password: String, // Required for password change validation
    val new_password: String?,    // Nullable if not changing password
    val weight: Double,
    val height: Double
)