package com.example.fitnessapp

data class LoginRequest(
    val email: String? = null,
    val username: String? = null,
    val password: String
)
