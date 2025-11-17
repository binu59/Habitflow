package com.example.habitflow

import android.content.Intent
import android.graphics.Color
import android.icu.text.SimpleDateFormat
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.reflect.TypeToken
import java.util.Date
import java.util.Locale
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch





class EmojiMood : AppCompatActivity() {

    private lateinit var emojiGroup: RadioGroup
    private lateinit var notesEditText: EditText
    private lateinit var saveMoodButton: Button


    private lateinit var moodChart: LineChart

    private lateinit var db: HabitDataBase

    private lateinit var moodDao: MoodDao


    //Data storage
    private val moodList = mutableListOf<MoodEntry>()
    private lateinit var adapter: ArrayAdapter<String>



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = HabitDataBase.getDatabase(this)
        moodDao = db.moodDao()

        setContentView(R.layout.activity_emoji_mood)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navbar)


        bottomNav.menu.findItem(R.id.nav_emoji).isChecked = true



        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {

                    if (this !is MainActivity) {
                        startActivity(Intent(this, MainActivity::class.java))
                        overridePendingTransition(0, 0)
                    }
                    true
                }

                R.id.nav_emoji -> true

                R.id.nav_hydrate -> {

                    if (this !is HydrationReminder) {

                        startActivity(Intent(this, HydrationReminder::class.java))
                        overridePendingTransition(0, 0)
                    }
                    true
                }

                R.id.nav_dash -> {

                    if (this !is DashActivity) {

                        startActivity(Intent(this, DashActivity::class.java))
                        overridePendingTransition(0, 0)
                    }

                    true
                }

                else -> false
            }
        }



        initializeView()

        loadMoodData()



        updateMoodChart()



        saveMoodButton.setOnClickListener {

            saveMood()
        }


    }

    private fun initializeView() {

        emojiGroup = findViewById(R.id.emojiGroup)

        notesEditText = findViewById(R.id.notesEditText)

        saveMoodButton = findViewById(R.id.saveMoodButton)

        moodChart = findViewById(R.id.moodChart)

    }

    private fun saveMood() {

        val selectedEmojiId = emojiGroup.checkedRadioButtonId

        if (selectedEmojiId == -1) {
            Toast.makeText(this, "Please select a mood", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = findViewById<RadioButton>(selectedEmojiId)

        val mood = selectedRadioButton.text.toString()

        val notes = notesEditText.text.toString()

        val dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val moodEntry = MoodEntry(mood, notes, dateTime)

        // insert using coroutine
        lifecycleScope.launch {

            moodDao.insertMood(moodEntry)


            moodList.add(0, moodEntry)

            updateMoodChart()

            Toast.makeText(this@EmojiMood, "Mood saved successfully", Toast.LENGTH_SHORT).show()
        }


        emojiGroup.clearCheck()

        notesEditText.text.clear()
    }






    private fun loadMoodData() {

        lifecycleScope.launch {

            val savedList = moodDao.getAllMoods()
            moodList.clear()
            moodList.addAll(savedList)

            updateMoodChart()

        }

    }


    private fun updateMoodChart() {
        if (moodList.isEmpty()) return

        // Convert moods to numeric values (so chart can display them)
        val moodMap = mapOf(
            "😢" to 1f,
            "😐" to 2f,
            "😊" to 3f,
            "🤩" to 4f,
            "😠" to 0f
        )

        val moodEntries = ArrayList<Entry>()
        val days = ArrayList<String>()

        for ((index, moodEntry) in moodList.reversed().withIndex()) {

            val moodValue = moodMap[moodEntry.mood] ?: 0f
            moodEntries.add(Entry(index.toFloat(), moodValue))
            days.add(moodEntry.dateTime.split(" ")[0])

        }

        val dataSet = LineDataSet(moodEntries, "Mood Trend")

        dataSet.color = Color.parseColor("#3F51B5")

        dataSet.setCircleColor(Color.parseColor("#FF9800"))

        dataSet.lineWidth = 2f

        dataSet.circleRadius = 5f
        dataSet.valueTextSize = 10f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER

        val lineData = LineData(dataSet)
        moodChart.data = lineData

        val xAxis = moodChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = IndexAxisValueFormatter(days)
        xAxis.labelRotationAngle = -45f

        moodChart.axisLeft.axisMinimum = 0f
        moodChart.axisLeft.axisMaximum = 4.5f
        moodChart.axisRight.isEnabled = false

        moodChart.description.isEnabled = false
        moodChart.animateY(800)

        moodChart.invalidate()
    }


}