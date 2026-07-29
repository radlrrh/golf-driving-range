package com.elitefairway.golf.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val topLevelDestinations = setOf(
        R.id.dashboardFragment,
        R.id.lapanganFragment,
        R.id.riwayatFragment,
        R.id.profileFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.mainNavHost) as NavHostFragment
        val navController = navHost.navController

        binding.bottomNavigation.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isTopLevel = destination.id in topLevelDestinations
            binding.bottomNavigation.visibility =
                if (isTopLevel) android.view.View.VISIBLE else android.view.View.GONE
        }

        // Re-selecting a tab should pop back to its root rather than rebuild the stack.
        binding.bottomNavigation.setOnItemReselectedListener { /* no-op: stay at root */ }
    }
}
