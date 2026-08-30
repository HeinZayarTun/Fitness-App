package com.example.fitnessapp

import android.os.Bundle
import android.os.CountDownTimer
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fitnessapp.databinding.ActivityWeightliftingBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class Weightlifting : AppCompatActivity() {

    private lateinit var binding: ActivityWeightliftingBinding
    private var isWorkingOut = false
    private var startTime: Long = 0
    private var elapsedTime: Long = 0
    private lateinit var timer: CountDownTimer
    private var caloriesBurned = 0.0
    private var userWeight = 0f // User's body weight
    private var setsCompleted = 0
    private var repsCompleted = 0
    private var currentWeight = 0.0 // Weight being lifted

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeightliftingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep screen on during workout
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Get user weight from session
        val sessionManager = SessionManager(this)
        userWeight = sessionManager.getWeight()

        setupUI()
        setupButtons()
    }

    private fun setupUI() {
        // Setup toolbar with back button
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupButtons() {
        binding.fabStart.setOnClickListener {
            startWorkout()
        }

        binding.fabStop.setOnClickListener {
            pauseWorkout()
        }

        binding.fabReset.setOnClickListener {
            resetWorkout()
        }

        binding.fabSave.setOnClickListener {
            saveWorkout()
        }

        binding.btnAddSet.setOnClickListener {
            addSet()
        }

        binding.btnAddRep.setOnClickListener {
            addRep()
        }

        // Initially disable save and reset buttons
        binding.fabSave.isEnabled = false
        binding.fabReset.isEnabled = false
    }

    private fun startWorkout() {
        val weightInput = binding.etWeight.text.toString()
        if (weightInput.isBlank()) {
            Toast.makeText(this, "Please enter the weight you're lifting", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isWorkingOut) {
            isWorkingOut = true
            currentWeight = weightInput.toDouble()

            // Start timer
            startTime = System.currentTimeMillis()
            timer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    elapsedTime = System.currentTimeMillis() - startTime
                    updateTimerDisplay()
                    calculateMetrics()
                }
                override fun onFinish() {}
            }.start()

            // Update button states
            binding.fabStart.hide()
            binding.fabStop.show()
            binding.fabSave.isEnabled = false
            binding.fabReset.isEnabled = false
            binding.etWeight.isEnabled = false
        }
    }

    private fun pauseWorkout() {
        if (isWorkingOut) {
            isWorkingOut = false
            timer.cancel()

            // Update button states
            binding.fabStop.hide()
            binding.fabStart.show()
            binding.fabSave.isEnabled = true
            binding.fabReset.isEnabled = true
        }
    }

    private fun resetWorkout() {
        pauseWorkout()
        elapsedTime = 0
        caloriesBurned = 0.0
        setsCompleted = 0
        repsCompleted = 0
        currentWeight = 0.0
        updateDisplay()
        binding.etWeight.text?.clear()
        binding.etWeight.isEnabled = true
    }

    private fun saveWorkout() {
        // First validate all inputs
        if (elapsedTime <= 1000) { // At least 1 second of workout
            Toast.makeText(this, "Workout duration must be at least 1 second", Toast.LENGTH_SHORT).show()
            return
        }

        if (currentWeight <= 0) {
            Toast.makeText(this, "Please enter a valid weight", Toast.LENGTH_SHORT).show()
            return
        }

        if (setsCompleted <= 0) {
            Toast.makeText(this, "Please add at least one set", Toast.LENGTH_SHORT).show()
            return
        }

        if (repsCompleted <= 0) {
            Toast.makeText(this, "Please add at least one rep", Toast.LENGTH_SHORT).show()
            return
        }

        val sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId()

        // Calculate duration in minutes (minimum 1 minute if less than 60 seconds)
        val durationMin = maxOf(1, (elapsedTime / 60000).toInt())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = MyRetrofitInstance.api.createWeightliftingRecord(
                    WeightliftingRecord(
                        user_id = userId,
                        duration_min = durationMin,
                        sets = maxOf(1, setsCompleted), // Ensure at least 1 set
                        reps = maxOf(1, repsCompleted), // Ensure at least 1 rep
                        weight_kg = currentWeight,
                        calorie_burned_kcal = caloriesBurned,
                        recorded_at = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    )
                )

                runOnUiThread {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            if (it.status == "success") {
                                Toast.makeText(this@Weightlifting, "Workout saved!", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this@Weightlifting, "Failed to save workout: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        } ?: run {
                            Toast.makeText(this@Weightlifting, "Empty response from server", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@Weightlifting, "Server error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@Weightlifting, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateTimerDisplay() {
        val seconds = (elapsedTime / 1000).toInt() % 60
        val minutes = (elapsedTime / (1000 * 60) % 60).toInt()
        val hours = (elapsedTime / (1000 * 60 * 60)).toInt()

        binding.tvTimer.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun calculateMetrics() {
        // Calculate calories using both user's body weight and lifted weight
        // MET values:
        // - Light effort (small weights): 3.5
        // - Moderate effort: 5.0
        // - Vigorous effort (heavy weights): 6.0

        // Determine MET based on lifted weight relative to user's weight
        val relativeWeight = currentWeight / userWeight
        val met = when {
            relativeWeight < 0.25 -> 3.5 // Light effort
            relativeWeight < 0.5 -> 5.0 // Moderate effort
            else -> 6.0 // Vigorous effort
        }

        // Calculate calories: MET * (user weight + lifted weight) * time (hours) * intensity factor
        // Intensity factor accounts for sets and reps
        val timeHours = elapsedTime / (1000.0 * 60 * 60)
        val intensityFactor = 1 + (setsCompleted * repsCompleted * 0.001) // Small boost based on activity
        caloriesBurned = met * (userWeight + currentWeight) * timeHours * intensityFactor

        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvSets.text = setsCompleted.toString()
        binding.tvReps.text = repsCompleted.toString()
        binding.tvCalories.text = String.format("%.1f kcal", caloriesBurned)
    }

    private fun addSet() {
        setsCompleted = maxOf(0, setsCompleted) // Ensure not negative
        setsCompleted++
        if (isWorkingOut) {
            calculateMetrics()
        }
        updateDisplay()
    }

    private fun addRep() {
        repsCompleted = maxOf(0, repsCompleted) // Ensure not negative
        repsCompleted++
        if (isWorkingOut) {
            calculateMetrics()
        }
        updateDisplay()
    }
}