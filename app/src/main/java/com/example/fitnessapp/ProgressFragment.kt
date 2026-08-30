package com.example.fitnessapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.fitnessapp.databinding.FragmentProgressBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProgressViewModel by viewModels()
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDatePickers()
        setupButton()
        observeViewModel()
        loadData()
    }

    private fun setupDatePickers() {
        // Start Date Picker (defaults to today)
        binding.etStartDate.setOnClickListener {
            showDatePicker(true)
        }

        // End Date Picker
        binding.etEndDate.setOnClickListener {
            showDatePicker(false)
        }

        // Set default start date to today
        binding.etStartDate.setText(dateFormat.format(Date()))
    }

    private fun showDatePicker(isStartDate: Boolean) {
        val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(year, month, day)
            val dateString = dateFormat.format(calendar.time)

            if (isStartDate) {
                binding.etStartDate.setText(dateString)
            } else {
                binding.etEndDate.setText(dateString)
            }
        }

        DatePickerDialog(
            requireContext(),
            dateListener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            if (!isStartDate && binding.etStartDate.text?.isNotEmpty() == true) {
                // Set min date for end date to start date
                val startDate = dateFormat.parse(binding.etStartDate.text.toString())
                startDate?.time?.let { datePicker.minDate = it }
            }
            show()
        }
    }

    private fun setupButton() {
        binding.btnSaveTarget.setOnClickListener {
            saveNewTarget()
        }
    }

    private fun saveNewTarget() {
        val targetCalories = binding.etTargetCalories.text.toString().toDoubleOrNull()
        val startDate = binding.etStartDate.text.toString()
        val endDate = binding.etEndDate.text.toString()

        if (targetCalories == null || targetCalories <= 0) {
            Toast.makeText(requireContext(), "Please enter valid calorie target", Toast.LENGTH_SHORT).show()
            return
        }

        if (startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(requireContext(), "Please select both dates", Toast.LENGTH_SHORT).show()
            return
        }

        val start = dateFormat.parse(startDate)
        val end = dateFormat.parse(endDate)
        val today = dateFormat.parse(dateFormat.format(Date()))

        // Validate start date is today
        if (start != today) {
            Toast.makeText(requireContext(), "Start date must be today", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate end date is after start date
        if (end.before(start)) {
            Toast.makeText(requireContext(), "End date must be after start date", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveNewTarget(
            userId = SessionManager(requireContext()).getUserId(),
            targetCalories = targetCalories,
            startDate = startDate,
            endDate = endDate
        )
    }

    private fun observeViewModel() {
        viewModel.progressData.observe(viewLifecycleOwner, Observer { data ->
            data?.let { updateUI(it) }
        })

        viewModel.message.observe(viewLifecycleOwner, Observer { message ->
            message?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        })
    }

    private fun loadData() {
        val userId = SessionManager(requireContext()).getUserId()
        if (userId != -1) {
            viewModel.loadProgressData(userId)
        }
    }

    private fun updateUI(data: ProgressData) {
        // Update progress text
        binding.tvProgress.text = "${data.burnedCalories.toInt()}/${data.targetCalories.toInt()}"
        binding.tvProgressPercent.text = "${data.percent}%"

        // Update progress bar
        binding.progressBarLinear.progress = data.percent

        // Update target summary
        binding.tvTargetSummary.text =
            "Goal: ${data.targetCalories.toInt()} kcal by ${data.endDate}\n" +
                    "Progress: ${data.burnedCalories.toInt()} kcal burned"

        // Update heart fill (custom progress visualization)
        updateHeartProgress(data.percent)

        // Show celebration if goal achieved
        binding.tvCelebration.visibility = if (data.percent >= 100) View.VISIBLE else View.GONE
    }

    private fun updateHeartProgress(percent: Int) {
        // Calculate clip position based on progress percentage
        val clipHeight = (220 * (100 - percent) / 100).toInt()
        binding.ivHeartFill.clipBounds = android.graphics.Rect(
            0,
            clipHeight,
            220,
            220
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}