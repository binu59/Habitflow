package com.example.habitflow

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class spash1 : AppCompatActivity() {

    private lateinit var btnNext1: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spash1)

        btnNext1 = findViewById(R.id.spbtn1)

        btnNext1.setOnClickListener {
            val intent = Intent(this, Splash2::class.java)
            startActivity(intent)
            finish() // close splash 1
        }
    }
}
