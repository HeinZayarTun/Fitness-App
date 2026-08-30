package com.example.fitnessapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.fitnessapp.databinding.ActivityCyclingBinding
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

class Cycling : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityCyclingBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback
    private lateinit var googleMap: GoogleMap
    private var isTracking = false
    private var startTime: Long = 0
    private var elapsedTime: Long = 0
    private lateinit var timer: CountDownTimer
    private var distance = 0.0
    private var caloriesBurned = 0.0
    private var weight = 0f
    private var lastLocation: Location? = null
    private val pathPoints = mutableListOf<LatLng>()
    private var currentLocationMarker: com.google.android.gms.maps.model.Marker? = null

    // Permission request
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                startLocationUpdates()
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                startLocationUpdates()
            }
            else -> {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCyclingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep screen on during workout
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Get user weight from session
        weight = SessionManager(this).getWeight()

        setupUI()
        setupLocationClient()
        setupButtons()
    }

    private fun setupUI() {
        // Setup toolbar with back button
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Setup map fragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    private fun setupLocationClient() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationRequest = LocationRequest.create().apply {
            interval = 5000
            fastestInterval = 3000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)
                locationResult.lastLocation?.let { location ->
                    updateLocation(location)
                }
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

    @SuppressLint("MissingPermission")
    private fun startWorkout() {
        if (!isTracking) {
            isTracking = true

            // Check location permissions
            if (checkLocationPermissions()) {
                startLocationUpdates()
            } else {
                requestLocationPermissions()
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
        if (isTracking) {
            isTracking = false

            // Stop location updates
            stopLocationUpdates()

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
        distance = 0.0
        caloriesBurned = 0.0
        elapsedTime = 0
        pathPoints.clear()
        updateDisplay()
        clearMap()
    }

    private fun saveWorkout() {
        if (elapsedTime > 0) {
            val sessionManager = SessionManager(this)
            val userId = sessionManager.getUserId()

            // Check for valid user ID
            if (userId == 0) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
                return
            }

            // Calculate duration in minutes
            val durationMin = (elapsedTime / 60000).toInt()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = MyRetrofitInstance.api.createCyclingRecord(
                        CyclingRecord(
                            user_id = userId,
                            distance_km = distance,
                            duration_min = durationMin,
                            calorie_burned_kcal = caloriesBurned,
                            recorded_at = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                        )
                    )

                    runOnUiThread {
                        if (response.isSuccessful) {
                            response.body()?.let { apiResponse ->
                                if (apiResponse.status == "success") {
                                    Toast.makeText(this@Cycling, "Workout saved!", Toast.LENGTH_SHORT).show()
                                    finish()
                                } else {
                                    Toast.makeText(
                                        this@Cycling,
                                        "Failed to save: ${apiResponse.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } ?: run {
                                Toast.makeText(
                                    this@Cycling,
                                    "Empty response from server",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                            Toast.makeText(
                                this@Cycling,
                                "Server error: $errorMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@Cycling,
                            "Network error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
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
        // Avoid division by zero
        if (elapsedTime == 0L || distance == 0.0) return

        val timeHours = elapsedTime / (1000.0 * 60 * 60)
        val speed = distance / timeHours // km/h

        // Assign MET based on speed
        val met = when {
            speed < 16 -> 4.0
            speed < 19 -> 6.0
            speed < 22 -> 8.0
            speed < 25 -> 10.0
            speed < 30 -> 12.0
            else -> 15.8
        }

        // Calculate calories burned
        caloriesBurned = met * weight * timeHours

        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvDistance.text = String.format("%.2f km", distance)
        binding.tvCalories.text = String.format("%.1f kcal", caloriesBurned)
    }

    @SuppressLint("MissingPermission")
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isCompassEnabled = true

        if (checkLocationPermissions()) {
            googleMap.isMyLocationEnabled = false // We'll use our custom marker instead
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

                    // Add initial marker
                    addCustomMarker(latLng)
                }
            }
        }
    }

    private fun updateLocation(location: Location) {
        val latLng = LatLng(location.latitude, location.longitude)

        // Add point to path
        pathPoints.add(latLng)

        // Draw path
        if (pathPoints.size > 1) {
            googleMap.addPolyline(
                PolylineOptions()
                    .addAll(pathPoints)
                    .color(Color.BLUE)
                    .width(8f)
            )
        }

        // Calculate distance
        lastLocation?.let {
            distance += it.distanceTo(location) / 1000 // convert to km
        }
        lastLocation = location

        // Update marker position
        updateCustomMarker(latLng)

        // Update map camera
        googleMap.moveCamera(CameraUpdateFactory.newLatLng(latLng))

        // Update metrics
        calculateMetrics()
    }

    private fun addCustomMarker(position: LatLng) {
        // Convert cyclist.png drawable to bitmap
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.cyclist)
        val smallMarker = Bitmap.createScaledBitmap(bitmap, 100, 100, false)

        currentLocationMarker = googleMap.addMarker(
            MarkerOptions()
                .position(position)
                .icon(BitmapDescriptorFactory.fromBitmap(smallMarker))
                .anchor(0.5f, 0.5f) // Center the marker
        )
    }

    private fun updateCustomMarker(position: LatLng) {
        currentLocationMarker?.let {
            it.position = position
        } ?: run {
            addCustomMarker(position)
        }
    }

    private fun clearMap() {
        googleMap.clear()
        currentLocationMarker = null
        if (checkLocationPermissions()) {
            try {
                googleMap.isMyLocationEnabled = false
                // Re-add the marker if we have a last location
                lastLocation?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    addCustomMarker(latLng)
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    private fun checkLocationPermissions(): Boolean {
        return (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }

    private fun requestLocationPermissions() {
        locationPermissionRequest.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        if (checkLocationPermissions()) {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onResume() {
        super.onResume()
        if (isTracking && checkLocationPermissions()) {
            startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }
}