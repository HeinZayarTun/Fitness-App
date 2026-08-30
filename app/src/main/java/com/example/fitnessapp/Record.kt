package com.example.fitnessapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fitnessapp.databinding.ActivityRecordBinding
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class Record : AppCompatActivity() {
    private lateinit var binding: ActivityRecordBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: RecordsAdapter
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sessionManager = SessionManager(this)
        userId = sessionManager.getUserId()

        setupRecyclerView()
        setupChart()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = RecordsAdapter { record ->
            deleteRecord(record)
        }
        binding.rvRecords.layoutManager = LinearLayoutManager(this)
        binding.rvRecords.adapter = adapter
    }

    private fun setupChart() {
        with(binding.barChart) {
            description.isEnabled = false
            setDrawGridBackground(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisLeft.axisMinimum = 0f
            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                val running = async { MyRetrofitInstance.api.getRunningRecords(userId) }
                val cycling = async { MyRetrofitInstance.api.getCyclingRecords(userId) }
                val weightlifting = async { MyRetrofitInstance.api.getWeightliftingRecords(userId) }

                val allRecords = mutableListOf<ActivityRecord>().apply {
                    addAll(processRunningRecords(running.await().body()?.runs))
                    addAll(processCyclingRecords(cycling.await().body()?.cycles))
                    addAll(processWeightliftingRecords(weightlifting.await().body()?.lifts))
                }

                if (allRecords.isEmpty()) {
                    binding.tvNoRecords.visibility = View.VISIBLE
                    binding.barChart.visibility = View.GONE
                } else {
                    binding.tvNoRecords.visibility = View.GONE
                    binding.barChart.visibility = View.VISIBLE
                    updateChart(allRecords)
                    adapter.submitList(allRecords.sortedByDescending { it.recordedAt })
                }
            } catch (e: Exception) {
                Toast.makeText(this@Record, "Error loading records", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    private fun processRunningRecords(records: List<RunningRecord>?): List<ActivityRecord> {
        return records?.map {
            ActivityRecord(
                id = it.id,
                type = "running",
                title = "Running",
                details = "Distance: ${it.distance_km} km | Duration: ${it.duration_min} min",
                calories = it.calorie_burned_kcal,
                recordedAt = it.recorded_at
            )
        } ?: emptyList()
    }

    private fun processCyclingRecords(records: List<CyclingRecord>?): List<ActivityRecord> {
        return records?.map {
            ActivityRecord(
                id = it.id,
                type = "cycling",
                title = "Cycling",
                details = "Distance: ${it.distance_km} km | Duration: ${it.duration_min} min",
                calories = it.calorie_burned_kcal,
                recordedAt = it.recorded_at
            )
        } ?: emptyList()
    }

    private fun processWeightliftingRecords(records: List<WeightliftingRecord>?): List<ActivityRecord> {
        return records?.map {
            ActivityRecord(
                id = it.id,
                type = "weightlifting",
                title = "Weightlifting",
                details = "Sets: ${it.sets} | Reps: ${it.reps} | Weight: ${it.weight_kg} kg",
                calories = it.calorie_burned_kcal,
                recordedAt = it.recorded_at
            )
        } ?: emptyList()
    }

    private fun updateChart(records: List<ActivityRecord>) {
        // Group total calories by activity type
        val activityCaloriesMap = records.groupBy { it.type }
            .mapValues { entry -> entry.value.sumOf { it.calories } }

        val activityTypes = listOf("running", "cycling", "weightlifting")
        val activityLabels = mapOf(
            "running" to "Running",
            "cycling" to "Cycling",
            "weightlifting" to "Weightlifting"
        )

        // Ensure the order and presence of all three activities
        val entries = activityTypes.mapIndexed { index, type ->
            val calories = activityCaloriesMap[type] ?: 0.0
            BarEntry(index.toFloat(), calories.toFloat())
        }

        val dataSet = BarDataSet(entries, "Calories Burned per Activity").apply {
            color = Color.parseColor("#4CAF50")
            valueTextColor = Color.BLACK
            valueTextSize = 14f
        }

        binding.barChart.apply {
            data = BarData(dataSet)
            xAxis.apply {
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return activityLabels[activityTypes.getOrNull(value.toInt())] ?: ""
                    }
                }
                granularity = 1f
                setDrawGridLines(false)
                setDrawAxisLine(true)
                position = XAxis.XAxisPosition.BOTTOM
                labelRotationAngle = 0f
            }
            axisLeft.axisMinimum = 0f
            axisRight.isEnabled = false
            description.isEnabled = false
            legend.isEnabled = false
            animateY(1000)
            invalidate()
        }
    }


    private fun deleteRecord(record: ActivityRecord) {
        lifecycleScope.launch {
            try {
                val request = DeleteRecordRequest(record.id)
                val response = when (record.type) {
                    "running" -> MyRetrofitInstance.api.deleteRunningRecord(request)
                    "cycling" -> MyRetrofitInstance.api.deleteCyclingRecord(request)
                    "weightlifting" -> MyRetrofitInstance.api.deleteWeightliftingRecord(request)
                    else -> throw Exception("Unknown record type")
                }

                if (response.isSuccessful && response.body()?.status == "success") {
                    loadData() // Refresh data
                    Toast.makeText(this@Record, "Record deleted", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@Record, "Delete failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@Record, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }
}