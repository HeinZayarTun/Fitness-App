package com.example.fitnessapp

data class LogoutRequest(

    val verification_code: String // This MUST match what your logout.php expects
)