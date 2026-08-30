package com.example.fitnessapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.fitnessapp.Record
import com.example.fitnessapp.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Setup logout button
        binding.logoutButton.setOnClickListener {
            logoutUser()
        }

        // Setup FAB to open RecordActivity
        binding.fabShowHistory.setOnClickListener {
            startActivity(Intent(this, Record::class.java))
        }

        // Setup bottom navigation
        val bottomNav: BottomNavigationView = binding.bottomNavigation
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.navigation_progress -> {
                    loadFragment(ProgressFragment())
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        // Load default fragment
        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.navigation_home
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun logoutUser() {
        val verificationCode = sessionManager.getAuthToken()
        if (verificationCode != null) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val logoutRequest = LogoutRequest(verificationCode)
                    val response = MyRetrofitInstance.api.logout(logoutRequest)

                    runOnUiThread {
                        if (response.isSuccessful && response.body()?.status == "success") {
                            sessionManager.clearSession()
                            navigateToLogin()
                        } else {
                            // If logout API fails, still clear local session
                            sessionManager.clearSession()
                            navigateToLogin()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        // Even if network fails, clear local session
                        sessionManager.clearSession()
                        navigateToLogin()
                    }
                }
            }
        } else {
            // No token, just clear and navigate
            sessionManager.clearSession()
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, Login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}