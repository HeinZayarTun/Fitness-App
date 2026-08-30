package com.example.fitnessapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Response
import java.util.Date

class ProgressViewModel : ViewModel() {
    private val _progressData = MutableLiveData<ProgressData>()
    val progressData: LiveData<ProgressData> = _progressData

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun loadProgressData(userId: Int) {
        viewModelScope.launch {
            try {
                // 1. Get current target
                val targetResponse: Response<TargetResponse> =
                    MyRetrofitInstance.api.getCurrentTarget(userId)

                if (targetResponse.isSuccessful) {
                    val target = targetResponse.body()?.targets?.firstOrNull()

                    if (target != null) {
                        // 2. Get burned calories from all activities
                        val burnedCalories = calculateBurnedCalories(userId, target.start_date, target.end_date)

                        // 3. Calculate progress
                        val percent = ((burnedCalories / target.target_kcal_burned) * 100).toInt().coerceAtMost(100)

                        // 4. Update LiveData
                        _progressData.postValue(
                            ProgressData(
                                targetCalories = target.target_kcal_burned,
                                burnedCalories = burnedCalories,
                                percent = percent,
                                startDate = target.start_date,
                                endDate = target.end_date
                            )
                        )
                    } else {
                        _message.postValue("No active goals found")
                    }
                } else {
                    _message.postValue("Failed to load goals")
                }
            } catch (e: Exception) {
                _message.postValue("Network error: ${e.message}")
            }
        }
    }

    private suspend fun calculateBurnedCalories(userId: Int, startDate: String, endDate: String): Double {
        var totalCalories = 0.0

        // Get running calories
        val runningResponse: Response<RunningResponse> =
            MyRetrofitInstance.api.getRunningByDateRange(userId, startDate, endDate)
        runningResponse.body()?.runs?.forEach { totalCalories += it.calorie_burned_kcal }

        // Get cycling calories
        val cyclingResponse: Response<CyclingResponse> =
            MyRetrofitInstance.api.getCyclingByDateRange(userId, startDate, endDate)
        cyclingResponse.body()?.cycles?.forEach { totalCalories += it.calorie_burned_kcal }

        // Get weightlifting calories
        val liftingResponse: Response<WeightliftingResponse> =
            MyRetrofitInstance.api.getWeightliftingByDateRange(userId, startDate, endDate)
        liftingResponse.body()?.lifts?.forEach { totalCalories += it.calorie_burned_kcal }

        return totalCalories
    }

    fun saveNewTarget(userId: Int, targetCalories: Double, startDate: String, endDate: String) {
        viewModelScope.launch {
            try {
                val response: Response<ApiResponse> = MyRetrofitInstance.api.createTarget(
                    CreateTargetRequest(
                        user_id = userId,
                        target_kcal_burned = targetCalories,
                        start_date = startDate,
                        end_date = endDate
                    )
                )

                if (response.isSuccessful) {
                    _message.postValue("Goal saved successfully!")
                    loadProgressData(userId) // Refresh data
                } else {
                    _message.postValue("Failed to save goal")
                }
            } catch (e: Exception) {
                _message.postValue("Network error: ${e.message}")
            }
        }
    }
}