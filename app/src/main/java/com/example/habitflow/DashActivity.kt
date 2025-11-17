package com.example.habitflow

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DashActivity : AppCompatActivity() {

    private lateinit var lastMoodText: TextView
    private lateinit var streakText: TextView
    private lateinit var moodHistoryContainer: LinearLayout

    private lateinit var moodHistoryOverlay: LinearLayout
    private lateinit var viewHistoryButton: Button

    private lateinit var closeMoodHistoryButton: Button
    private lateinit var chart: BarChart

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_dash)


        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navbar)

        bottomNav.selectedItemId = R.id.nav_dash

        bottomNav.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_emoji -> {

                    startActivity(Intent(this, EmojiMood::class.java))
                    overridePendingTransition(0, 0)
                    true

                }

                R.id.nav_dash -> true

                R.id.nav_hydrate -> {

                    startActivity(Intent(this, HydrationReminder::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                else -> false
            }
        }


        lastMoodText = findViewById(R.id.lastMoodText)

        streakText = findViewById(R.id.streakText)

        moodHistoryContainer = findViewById(R.id.moodHistoryContainer)

        moodHistoryOverlay = findViewById(R.id.moodHistoryOverlay)

        viewHistoryButton = findViewById(R.id.viewHistoryButton)

        closeMoodHistoryButton = findViewById(R.id.closeMoodHistoryButton)

        chart = findViewById(R.id.hydrationBarChart)




        lifecycleScope.launch {

            displayMoodDashboard()
            displayHydrationChart()

        }

        viewHistoryButton.setOnClickListener {

            moodHistoryOverlay.alpha = 0f

            moodHistoryOverlay.visibility = View.VISIBLE

            moodHistoryOverlay.animate().alpha(1f).setDuration(300).start()

        }


        // Close overlay
        closeMoodHistoryButton.setOnClickListener {

            moodHistoryOverlay.animate().alpha(0f).setDuration(200).withEndAction {
                moodHistoryOverlay.visibility = View.GONE

            }.start()
        }

    }


    // Hydration Chart

    private suspend fun displayHydrationChart() {

        val db = HabitDataBase.getDatabase(this)
        val hydrationDao = db.hydrationDao()

        val records = hydrationDao.getLast7Records().reversed() // suspend function

        if (records.isEmpty()) {

            chart.clear()

            chart.description.text = "No hydration data yet"

            chart.invalidate()
            return

        }

        val entries = mutableListOf<BarEntry>()

        val dateLabels = mutableListOf<String>()

        val sdf = SimpleDateFormat("MM-dd", Locale.getDefault())

        var index = 0f

        records.forEach { record ->

            entries.add(BarEntry(index, record.waterCount.toFloat()))
            // Convert String date to display format
            val dateStr = record.date

            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)

            dateLabels.add(if (date != null) sdf.format(date) else dateStr.takeLast(5))

            index += 1f
        }

        val dataSet = BarDataSet(entries, "Glasses per Day")

        dataSet.color = ContextCompat.getColor(this, R.color.green)

        val data = BarData(dataSet)


        chart.data = data
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(dateLabels)
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.axisRight.isEnabled = false
        chart.animateY(1000)
        chart.invalidate()

    }


    //Mood Dashboard
    private suspend fun displayMoodDashboard() {

        val db = HabitDataBase.getDatabase(this)
        val moodDao = db.moodDao()

        val moodList = moodDao.getAllMoods().sortedByDescending { it.id }

        if (moodList.isEmpty()) {

            lastMoodText.text = "No mood entries yet 😶"

            streakText.text = "Streak: 0 days"

            moodHistoryContainer.removeAllViews()

            return

        }

        // Last mood
        val lastMood = moodList.first().mood

        lastMoodText.text = "Last mood: $lastMood"

        // Streak calculation
        streakText.text = "Streak: ${calculateStreak(moodList)} days"

        // Mood history display
        moodHistoryContainer.removeAllViews()

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        moodList.take(7).forEach { entry ->

            val itemLayout = LinearLayout(this)

            itemLayout.orientation = LinearLayout.HORIZONTAL

            itemLayout.setPadding(0, 8, 0, 8)

            val tv = TextView(this)

            val dateStr = entry.dateTime.split(" ")[0]

            tv.text = "$dateStr → ${entry.mood}"

            tv.textSize = 16f

            tv.setTextColor(ContextCompat.getColor(this, android.R.color.black))

            tv.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            // Delete button
            val deleteBtn = Button(this)

            deleteBtn.text = "Delete"

            deleteBtn.textSize = 12f

            deleteBtn.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_light))

            deleteBtn.setTextColor(ContextCompat.getColor(this, android.R.color.white))

            val btnParams = LinearLayout.LayoutParams(

                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT

            )

            btnParams.marginStart = 16

            deleteBtn.layoutParams = btnParams

            deleteBtn.setOnClickListener {

                lifecycleScope.launch {

                    moodDao.deleteMood(entry)

                    displayMoodDashboard() // Refresh the list

                    Toast.makeText(this@DashActivity, "Mood deleted", Toast.LENGTH_SHORT).show()

                }
            }

            itemLayout.addView(tv)

            itemLayout.addView(deleteBtn)

            moodHistoryContainer.addView(itemLayout)
        }
    }



    //Streak Calculation

    private fun calculateStreak(moodList: List<MoodEntry>): Int {

        if (moodList.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val dates = moodList.map { sdf.parse(it.dateTime.split(" ")[0])!! }

            .distinct()
            .sortedDescending()

        var streak = 1

        for (i in 0 until dates.size - 1) {

            val diff = (dates[i].time - dates[i + 1].time) / (1000 * 60 * 60 * 24)

            if (diff == 1L) streak++ else break
            
        }
        return streak
    }
}
