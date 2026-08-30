package com.example.fitnessapp

data class RunningResponse(
    val status: String,
    val message: String?,
    val runs: List<RunningRecord>
)
