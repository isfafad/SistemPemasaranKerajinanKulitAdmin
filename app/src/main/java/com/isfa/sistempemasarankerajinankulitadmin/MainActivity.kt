package com.isfa.sistempemasarankerajinankulitadmin

import android.content.Intent
import android.os.Bundle
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_history,
                R.id.navigation_manage_product,
                R.id.navigation_incoming_order,
                R.id.navigation_profile
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val targetFragment = intent?.getStringExtra(EXTRA_TARGET_FRAGMENT)

        if (targetFragment == FRAGMENT_KELOLA_PRODUK) {
            binding.navView.selectedItemId = R.id.navigation_manage_product
            intent.removeExtra(EXTRA_TARGET_FRAGMENT)
        } else if (targetFragment == FRAGMENT_PESANAN_MASUK){
            binding.navView.selectedItemId = R.id.navigation_incoming_order
            intent.removeExtra(EXTRA_TARGET_FRAGMENT)
        }
    }

    companion object {
        const val EXTRA_TARGET_FRAGMENT = "EXTRA_TARGET_FRAGMENT"
        const val FRAGMENT_KELOLA_PRODUK = "FRAGMENT_KELOLA_PRODUK"
        const val FRAGMENT_PESANAN_MASUK = "FRAGMENT_PESANAN_MASUK"
    }
}