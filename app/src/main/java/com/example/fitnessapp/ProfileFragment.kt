package com.example.fitnessapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fitnessapp.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        // Load current user data
        loadUserData()

        binding.btnSave.setOnClickListener {
            updateProfile()
        }
    }

    private fun loadUserData() {
        val email = sessionManager.getUserEmail()
        val height = sessionManager.getHeight()
        val weight = sessionManager.getWeight()

        binding.tvLoggedInUserName.text = email ?: "User"
        if (height != 0f) {
            binding.etHeight.setText(height.toString())
        }
        if (weight != 0f) {
            binding.etWeight.setText(weight.toString())
        }
    }

    private fun updateProfile() {
        val email = sessionManager.getUserEmail() ?: run {
            showToast("User email not found")
            return
        }

        val currentPassword = binding.etCurrentPassword.text.toString()
        val newPassword = binding.etNewPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        // Validate password change if new password is provided
        if (newPassword.isNotEmpty()) {
            if (currentPassword.isEmpty()) {
                binding.etCurrentPassword.error = "Current password is required"
                return
            }
            if (newPassword != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords don't match"
                return
            }
            if (newPassword.length < 6) {
                binding.etNewPassword.error = "Password must be at least 6 characters"
                return
            }
        }

        // Parse weight and height
        val weight = try {
            binding.etWeight.text.toString().toDouble()
        } catch (e: NumberFormatException) {
            showToast("Please enter a valid weight")
            return
        }

        val height = try {
            binding.etHeight.text.toString().toDouble()
        } catch (e: NumberFormatException) {
            showToast("Please enter a valid height")
            return
        }

        val request = UpdateProfileRequest(
            email = email,
            current_password = currentPassword,
            new_password = if (newPassword.isNotEmpty()) newPassword else null,
            weight = weight,
            height = height
        )

        lifecycleScope.launch {
            try {
                val response = MyRetrofitInstance.api.updateProfile(request)
                if (response.isSuccessful && response.body()?.status == "success") {
                    // Update local session data
                    sessionManager.saveUserHeight(height.toFloat())
                    sessionManager.saveUserWeight(weight.toFloat())
                    showToast("Profile updated successfully")

                    // Clear password fields if update was successful
                    binding.etCurrentPassword.text?.clear()
                    binding.etNewPassword.text?.clear()
                    binding.etConfirmPassword.text?.clear()
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update profile"
                    showToast(errorMessage)
                }
            } catch (e: Exception) {
                showToast("Network error: ${e.message}")
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}