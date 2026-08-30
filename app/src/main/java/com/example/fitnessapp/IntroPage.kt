package com.example.fitnessapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.airbnb.lottie.LottieAnimationView

class IntroPage : AppCompatActivity() {

    private lateinit var fitnessAnimation: LottieAnimationView
    private lateinit var loadingAnimation: LottieAnimationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_intro_page)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize LottieAnimationViews
        fitnessAnimation = findViewById(R.id.fitness)
        loadingAnimation = findViewById(R.id.load)

        // Initially show the fitness animation and hide the loading animation
        fitnessAnimation.visibility = View.VISIBLE
        loadingAnimation.visibility = View.GONE

        // Use a Handler to delay the transition to the next animation/activity
        Handler(Looper.getMainLooper()).postDelayed({
            fitnessAnimation.visibility = View.GONE
            loadingAnimation.visibility = View.VISIBLE
            loadingAnimation.playAnimation()

            Handler(Looper.getMainLooper()).postDelayed({
                val sessionManager = SessionManager(this@IntroPage)
                val intent = if (sessionManager.isLoggedIn()) {
                    Intent(this@IntroPage, MainActivity::class.java)
                } else {
                    Intent(this@IntroPage, Login::class.java)
                }
                startActivity(intent)
                finish()
            }, 3000)
        }, 3000)
    }
}