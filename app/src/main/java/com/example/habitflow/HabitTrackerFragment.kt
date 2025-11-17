package com.example.habitflow


import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habitflow.Habit
import com.example.habitflow.HabitAdapter
import com.example.habitflow.R
import kotlinx.coroutines.launch

class HabitTrackerFragment : Fragment(R.layout.fragment_habit_tracker) {


    private lateinit var habitAdapter: HabitAdapter
    private var habits = mutableListOf<Habit>()

    private lateinit var habitDao: HabitDao

    override fun onCreateView(

        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        Log.d("HabitTrackerFragment", "onCreateView called")

        val view = inflater.inflate(R.layout.fragment_habit_tracker, container, false)

        val db = HabitDataBase.getDatabase(requireContext())
        habitDao = db.habitDao()

        val habitRecycler = view.findViewById<RecyclerView>(R.id.habitRecycler)
        val habitInput = view.findViewById<EditText>(R.id.habitInput)
        val addHabitButton = view.findViewById<Button>(R.id.addHabitButton)
        val progressText = view.findViewById<TextView>(R.id.progressText)

        habitAdapter = HabitAdapter(requireContext(), habits) {

            updateProgress(progressText)
        }

        habitRecycler.layoutManager = LinearLayoutManager(requireContext())

        habitRecycler.adapter = habitAdapter

        lifecycleScope.launch {

            habits.clear()
            habits.addAll(habitDao.getAllHabits())
            habitAdapter.notifyDataSetChanged()
            updateProgress(progressText)

        }

        addHabitButton.setOnClickListener {

            val habitName = habitInput.text.toString()

            if (habitName.isNotEmpty()) {

                val newHabit = Habit(name = habitName)

                lifecycleScope.launch {

                    habitDao.insertHabit(newHabit)
                    habits.add(newHabit)
                    habitAdapter.notifyItemInserted(habits.size - 1)

                    updateProgress(progressText)

                }
                habitInput.text.clear()
            }
        }

        updateProgress(progressText)

        return view
    }

    private fun updateProgress(progressText: TextView) {

        val completedCount = habits.count { it.completed }

        val percentage = if (habits.isNotEmpty()) (completedCount * 100 / habits.size) else 0

        progressText.text = "Progress: $percentage%"
    }
}
