package com.example.fitnessapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Chronometer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView
import com.example.fitnessapp.databinding.ActivityRunningBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class Running : AppCompatActivity(), SensorEventListener {
    private lateinit var binding: ActivityRunningBinding
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var stepCount = 0
    private var initialSteps = 0
    private var isRunning = false
    private var startTime: Long = 0
    private var elapsedTime: Long = 0
    private lateinit var timer: CountDownTimer
    private var caloriesBurned = 0.0
    private var distance = 0.0
    private var height = 0f
    private var weight = 0f

    // Permission request code
    private val REQUEST_ACTIVITY_RECOGNITION_PERMISSION = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRunningBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep screen on during workout
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Setup session manager
        val sessionManager = SessionManager(this)
        height = sessionManager.getHeight()
        weight = sessionManager.getWeight()

        setupUI()
        setupSensors()
        setupButtons()
    }

    private fun setupUI() {
        // Setup Lottie animation
        val animationView: LottieAnimationView = binding.animationView
        animationView.setAnimation(R.raw.running_cartoon)
        animationView.playAnimation()
        animationView.loop(true)

        // Setup toolbar with back button
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (stepSensor == null) {
            Toast.makeText(this, "Step counter sensor not available", Toast.LENGTH_SHORT).show()
        } else {
            // Check permission for activity recognition (required for step counter on some devices)
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                    arrayOf(Manifest.permission.ACTIVITY_RECOGNITION),
                    REQUEST_ACTIVITY_RECOGNITION_PERMISSION
                )
            }
        }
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

        // Initially disable save and reset buttons
        binding.fabSave.isEnabled = false
        binding.fabReset.isEnabled = false
    }

    private fun startWorkout() {
        if (!isRunning) {
            isRunning = true

            // Register sensor listener
            stepSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)

                // Get initial step count
                initialSteps = stepCount
            }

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
        }
    }

    private fun pauseWorkout() {
        if (isRunning) {
            isRunning = false

            // Unregister sensor listener
            sensorManager.unregisterListener(this)

            // Stop timer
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
        stepCount = 0
        initialSteps = 0
        elapsedTime = 0
        caloriesBurned = 0.0
        distance = 0.0
        updateDisplay()
    }

    private fun saveWorkout() {
        if (elapsedTime > 0) {
            val sessionManager = SessionManager(this)
            val userId = sessionManager.getUserId()

            // Ensure minimum duration of 1 minute
            val durationMin = ceil(elapsedTime / 60000.0).toInt().coerceAtLeast(1)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val record = RunningRecord(
                        user_id = userId,
                        distance_km = distance,
                        duration_min = durationMin,
                        calorie_burned_kcal = caloriesBurned,
                        recorded_at = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    )

                    Log.d("RunningActivity", "Saving record: $record")

                    val response = MyRetrofitInstance.api.createRunningRecord(record)

                    runOnUiThread {
                        if (response.isSuccessful) {
                            when (response.body()?.status) {
                                "success" -> {
                                    Toast.makeText(this@Running, "Workout saved!", Toast.LENGTH_SHORT).show()
                                    finish()
                                }
                                else -> {
                                    val errorMsg = response.body()?.message ?: "Unknown server error"
                                    Log.e("RunningActivity", "Save failed: $errorMsg")
                                    Toast.makeText(this@Running, "Failed to save: $errorMsg", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e("RunningActivity", "HTTP error: ${response.code()}, $errorBody")
                            Toast.makeText(this@Running, "Server error: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("RunningActivity", "Save error: ${e.message}", e)
                    runOnUiThread {
                        Toast.makeText(this@Running, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(this, "No workout data to save", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTimerDisplay() {
        val seconds = (elapsedTime / 1000).toInt() % 60
        val minutes = (elapsedTime / (1000 * 60) % 60).toInt()
        val hours = (elapsedTime / (1000 * 60 * 60)).toInt()

        binding.tvTimer.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun calculateMetrics() {
        // Calculate distance using stride length
        val strideLength = height * 0.414f / 100 // convert cm to meters
        distance = (stepCount - initialSteps) * strideLength.toDouble() / 1000 // convert to km

        // Calculate calories: weight × distance × 1.036
        caloriesBurned = weight * distance * 1.036

        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvSteps.text = (stepCount - initialSteps).toString()
        binding.tvDistance.text = String.format("%.2f km", distance)
        binding.tvCalories.text = String.format("%.1f kcal", caloriesBurned)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                stepCount = it.values[0].toInt()
                binding.tvSteps.text = (stepCount - initialSteps).toString()
                calculateMetrics()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_ACTIVITY_RECOGNITION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, setup sensors again
                setupSensors()
            } else {
                Toast.makeText(this, "Permission needed for step tracking", Toast.LENGTH_SHORT).show()
            }
        }
    }

}