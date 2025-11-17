package com.example.habitflow

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch




class HydrationReminder : AppCompatActivity() {

    // View declarations
    private lateinit var tvIntervalValue: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvNextReminder: TextView
    private lateinit var tvWaterCount: TextView
    private lateinit var seekBarInterval: SeekBar
    private lateinit var btnToggleReminder: Button
    private lateinit var btnPreset30: Button
    private lateinit var btnPreset60: Button
    private lateinit var btnPreset120: Button
    private lateinit var btnIncrement: Button
    private lateinit var btnDecrement: Button

    private lateinit var db: HabitDataBase

    private lateinit var hydrationDao: HydrationDao
    private var currentRecord: HydrationRecord? = null


    private var intervalMinutes = 1
    private var isReminderActive = false
    private var waterCount = 0

    companion object {
        const val CHANNEL_ID = "hydration_channel"
        const val NOTIFICATION_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hydration_reminder)

        // Initialize views
        initializeViews()




        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navbar)

        bottomNav.selectedItemId = R.id.nav_hydrate

        bottomNav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> if (this !is MainActivity) {
                    startActivity(Intent(this, MainActivity::class.java))
                }
                R.id.nav_emoji -> if (this !is EmojiMood) {
                    startActivity(Intent(this, EmojiMood::class.java))
                }
                R.id.nav_hydrate -> if (this !is HydrationReminder) {
                    startActivity(Intent(this, HydrationReminder::class.java))
                }

                R.id.nav_dash -> if (this !is DashActivity) {
                    startActivity(Intent(this, DashActivity::class.java))
                }

            }
            true
        }
        // Create notification channel
        createNotificationChannel()

        // Request notification permission
        requestNotificationPermission()

        // Load saved data
        loadSavedData()

        // Setup listeners
        setupListeners()

        // Update UI
        updateUI()
    }

    private fun initializeViews() {
        tvIntervalValue = findViewById(R.id.tvIntervalValue)
        tvStatus = findViewById(R.id.tvStatus)
        tvNextReminder = findViewById(R.id.tvNextReminder)
        tvWaterCount = findViewById(R.id.tvWaterCount)
        seekBarInterval = findViewById(R.id.seekBarInterval)
        btnToggleReminder = findViewById(R.id.btnToggleReminder)
        btnPreset30 = findViewById(R.id.btnPreset30)
        btnPreset60 = findViewById(R.id.btnPreset60)
        btnPreset120 = findViewById(R.id.btnPreset120)
        btnIncrement = findViewById(R.id.btnIncrement)
        btnDecrement = findViewById(R.id.btnDecrement)
    }

    private fun setupListeners() {

        seekBarInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {

                intervalMinutes = if (progress < 1) 1 else progress

                updateIntervalText()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                saveData()
                if (isReminderActive) {
                    // Restart with new interval
                    stopReminder()
                    startReminder()
                }
            }
        })

        // Toggle reminder button
        btnToggleReminder.setOnClickListener {
            if (isReminderActive) {
                stopReminder()
                Toast.makeText(this, "Reminders stopped", Toast.LENGTH_SHORT).show()
            } else {
                startReminder()
                Toast.makeText(this, "Reminders started!", Toast.LENGTH_SHORT).show()
            }
        }

        // Preset buttons
        btnPreset30.setOnClickListener {
            setInterval(30)
        }

        btnPreset60.setOnClickListener {
            setInterval(60)
        }

        btnPreset120.setOnClickListener {
            setInterval(120)
        }

        // Water counter buttons
        btnIncrement.setOnClickListener {
            waterCount++
            updateWaterCount()
            saveData()
        }

        btnDecrement.setOnClickListener {
            if (waterCount > 0) {
                waterCount--
                updateWaterCount()
                saveData()
            }
        }
    }

    private fun setInterval(minutes: Int) {
        intervalMinutes = minutes
        seekBarInterval.progress = minutes
        updateIntervalText()
        saveData()

        if (isReminderActive) {
            stopReminder()
            startReminder()
            Toast.makeText(this, "Interval updated to $minutes minutes", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startReminder() {

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(

            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L)

        // Schedule repeating alarm
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        isReminderActive = true
        saveData()
        updateUI()
    }

    private fun stopReminder() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)

        isReminderActive = false
        saveData()
        updateUI()
    }

    private fun updateUI() {
        updateIntervalText()
        updateWaterCount()

        if (isReminderActive) {
            // Active state
            btnToggleReminder.text = "STOP REMINDERS"
            btnToggleReminder.setBackgroundColor(Color.parseColor("#F44336"))

            tvStatus.text = "Reminders are ON ✓"
            tvStatus.setTextColor(Color.parseColor("#4CAF50"))

            // Calculate next reminder time
            val nextTime = Calendar.getInstance()
            nextTime.add(Calendar.MINUTE, intervalMinutes)
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            tvNextReminder.text = "Next reminder at ${timeFormat.format(nextTime.time)}"

        } else {
            // Inactive state
            btnToggleReminder.text = "START REMINDERS"
            btnToggleReminder.setBackgroundColor(Color.parseColor("#1E88E5"))

            tvStatus.text = "Reminders are OFF"
            tvStatus.setTextColor(Color.parseColor("#757575"))

            tvNextReminder.text = "Tap button above to start"
        }
    }

    private fun updateIntervalText() {

        tvIntervalValue.text = when {
            intervalMinutes < 60 -> "$intervalMinutes minutes"
            intervalMinutes == 60 -> "1 hour"
            intervalMinutes % 60 == 0 -> "${intervalMinutes / 60} hours"
            else -> "${intervalMinutes / 60}h ${intervalMinutes % 60}m"
        }
    }

    private fun updateWaterCount() {
        tvWaterCount.text = "$waterCount ${if (waterCount == 1) "glass" else "glasses"}"
    }


    private fun loadSavedData() {

        db = HabitDataBase.getDatabase(this)
        hydrationDao = db.hydrationDao()

        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

        lifecycleScope.launch {

            val record = hydrationDao.getRecordByDate(today)

            if (record != null) {

                currentRecord = record
                intervalMinutes = record.intervalMinutes
                isReminderActive = record.isReminderActive
                waterCount = record.waterCount

            } else {
                currentRecord = HydrationRecord(date = today)
                hydrationDao.insertRecord(currentRecord!!)
            }

            seekBarInterval.progress = intervalMinutes
            updateUI()
        }
    }


    private fun saveData() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

        lifecycleScope.launch {
            val record = HydrationRecord(
                date = today,
                waterCount = waterCount,
                intervalMinutes = intervalMinutes,
                isReminderActive = isReminderActive
            )
            hydrationDao.insertRecord(record)
        }
    }



    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val name = "Hydration Reminders"
            val descriptionText = "Notifications to remind you to drink water"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {

                description = descriptionText
                enableLights(true)
                lightColor = Color.BLUE
                enableVibration(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }




}