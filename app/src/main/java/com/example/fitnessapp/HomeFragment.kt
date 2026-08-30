package com.example.fitnessapp

import android.content.Intent // Import Intent for launching activities
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.fitnessapp.databinding.FragmentHomeBinding

// IMPORTANT: Make sure this import matches the actual name and package of your Running activity.
// If your activity class is named 'RunningActivity', then use 'com.example.fitnessapp.RunningActivity'
// If your activity class is named 'Running', then use 'com.example.fitnessapp.Running'
// Based on our last conversation, it seems your activity class is named 'Running'.
import com.example.fitnessapp.Running // Ensure this import is correct

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        // Listener for the "Start Run" button
        binding.buttonStartRunning.setOnClickListener {
            Toast.makeText(context, "Starting Running Workout!", Toast.LENGTH_SHORT).show()

            // --- FIX STARTS HERE ---
            // Create an Intent to launch the Running activity
            val intent = Intent(context, Running::class.java)
            // Start the activity
            startActivity(intent)
            // --- FIX ENDS HERE ---
        }

        // Listener for the "Start Ride" button
        binding.buttonStartCycling.setOnClickListener {
            Toast.makeText(context, "Starting Cycling Workout!", Toast.LENGTH_SHORT).show()
            val intent = Intent(context, Cycling::class.java)
            startActivity(intent)
        }

        // Listener for the "Start Lift" button
        binding.buttonStartWeightlifting.setOnClickListener {
            Toast.makeText(context, "Starting Weightlifting Workout!", Toast.LENGTH_SHORT).show()
            val intent = Intent(context, Weightlifting::class.java)
            startActivity(intent)
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}