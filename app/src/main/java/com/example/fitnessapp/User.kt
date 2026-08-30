package com.example.fitnessapp

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val height: Float,
    val weight: Float,
    val is_verified: Int
)
