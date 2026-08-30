package com.example.fitnessapp

data class LoginResponse(
    val status: String,
    val verification_code: String?,
    val user: User?,
    val message: String? = null

)