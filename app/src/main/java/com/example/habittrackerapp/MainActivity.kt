package com.example.habittrackerapp

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.habittrackerapp.databinding.ActivityMainBinding

class MainActivity : FragmentActivity() {

    private lateinit var binding: ActivityMainBinding

    companion object {
        private const val TAG = "MainActivity"
        private const val LOCAL_NETWORK_PERMISSION =
            "android.permission.ACCESS_LOCAL_NETWORK"
    }

    private val localNetworkPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                Log.d(TAG, "Local network permission granted.")
                onLocalNetworkPermissionGranted()
            } else {
                Log.e(TAG, "Local network permission denied.")
                onLocalNetworkPermissionDenied()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        val navController = navHostFragment.navController

        val autoLoggedIn = intent.getBooleanExtra("AUTO_LOGGED_IN", false)
        if (autoLoggedIn) {
            val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)
            navGraph.setStartDestination(R.id.homeFragment)
            navController.graph = navGraph
        }

        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment, R.id.profileFragment -> {
                    binding.bottomNav.visibility = View.VISIBLE
                }

                else -> {
                    binding.bottomNav.visibility = View.GONE
                }
            }
        }

        checkLocalNetworkPermission()

        Log.d(TAG, "onCreate: MainActivity created.")
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: MainActivity started.")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: MainActivity resumed.")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: MainActivity paused.")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: MainActivity stopped.")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart: MainActivity restarted.")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: MainActivity destroyed.")
    }

    private fun checkLocalNetworkPermission() {

        if (Build.VERSION.SDK_INT < 37) {
            onLocalNetworkPermissionGranted()
            return
        }

        if (ContextCompat.checkSelfPermission(
                this,
                LOCAL_NETWORK_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "Local network permission already granted.")
            onLocalNetworkPermissionGranted()
        } else {
            localNetworkPermissionLauncher.launch(
                LOCAL_NETWORK_PERMISSION
            )
        }
    }

    private fun onLocalNetworkPermissionGranted() {
        Log.d(TAG, "Network access is available.")
        Toast.makeText(this, "Local network permission granted.", Toast.LENGTH_SHORT).show()
    }

    private fun onLocalNetworkPermissionDenied() {
        Log.e(TAG, "Backend network access is unavailable.")
        Toast.makeText(this, "Local network permission is required to use the application.", Toast.LENGTH_LONG).show()
    }
}
