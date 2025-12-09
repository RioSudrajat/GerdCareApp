package com.gerdcare.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.gerdcare.app.fragments.HomeFragment
import com.gerdcare.app.fragments.EducationFragment
import com.gerdcare.app.fragments.RemindersFragment
import com.gerdcare.app.fragments.TipsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        // Set default fragment
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }
        
        checkNotificationPermission()

        // Setup bottom navigation listener
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_education -> {
                    loadFragment(EducationFragment())
                    true
                }
                R.id.nav_history -> {
                    loadFragment(com.gerdcare.app.fragments.HistoryFragment())
                    true
                }
                R.id.nav_reminders -> {
                    loadFragment(RemindersFragment())
                    true
                }
                R.id.nav_tips -> {
                    loadFragment(TipsFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    private fun checkNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkExactAlarmPermission()
        checkBatteryOptimization()
    }

    private fun checkExactAlarmPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(android.app.AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Izin Diperlukan")
                    .setMessage("Aplikasi memerlukan izin 'Alarms & Reminders' agar pengingat berbunyi tepat waktu. Harap izinkan di pengaturan.")
                    .setPositiveButton("Buka Pengaturan") { _, _ ->
                        startActivity(android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun checkBatteryOptimization() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val powerManager = getSystemService(android.os.PowerManager::class.java)
            if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Optimasi Baterai")
                    .setMessage("Agar alarm berbunyi tepat waktu (tanpa delay), harap matikan optimasi baterai untuk aplikasi ini.")
                    .setPositiveButton("Buka Pengaturan") { _, _ ->
                         val intent = android.content.Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                         intent.data = android.net.Uri.parse("package:$packageName")
                         startActivity(intent)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }
}