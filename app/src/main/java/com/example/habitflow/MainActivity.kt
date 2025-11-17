package com.example.habitflow

import com.example.habitflow.HabitTrackerFragment
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)


        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.habitTrackerContainer, HabitTrackerFragment())
                .commit()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navbar)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val fragment = HabitTrackerFragment()
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.habitTrackerContainer, fragment)
                        .commit()
                    true
                }
                R.id.nav_emoji -> {
                    if (this !is EmojiMood) {
                        startActivity(Intent(this, EmojiMood::class.java))
                    }
                    true
                }
                R.id.nav_hydrate -> {
                    if (this !is HydrationReminder) {
                        startActivity(Intent(this, HydrationReminder::class.java))
                    }
                    true
                }
                R.id.nav_dash -> {
                    if (this !is DashActivity) {
                        startActivity(Intent(this, DashActivity::class.java))
                    }
                    true
                }
                else -> false
            }
        }


            }
        }



