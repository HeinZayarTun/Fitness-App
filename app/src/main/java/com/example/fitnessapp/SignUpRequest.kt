package com.example.fitnessapp

data class SignUpRequest(
    val username: String,
    val email: String,
    val password: String,
    val height: Float,
    val weight: Float
)
