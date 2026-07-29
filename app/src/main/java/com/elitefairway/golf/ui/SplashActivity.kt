package com.elitefairway.golf.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.elitefairway.golf.databinding.ActivitySplashBinding
import com.elitefairway.golf.di.locator
import com.elitefairway.golf.ui.auth.AuthActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = finish()
        })

        Handler(Looper.getMainLooper()).postDelayed({ routeNext() }, SPLASH_DELAY_MS)
    }

    private fun routeNext() {
        if (isFinishing) return
        val destination = if (locator.sessionManager.isLoggedIn) {
            MainActivity::class.java
        } else {
            AuthActivity::class.java
        }
        startActivity(Intent(this, destination))
        finish()
    }

    private companion object {
        const val SPLASH_DELAY_MS = 1800L
    }
}
