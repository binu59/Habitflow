package com.example.habitflow

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitAdapter(

    private val context: Context,
    private val habits: MutableList<Habit>,
    private val onProgressUpdated: () -> Unit

) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitName: TextView = itemView.findViewById(R.id.habitName)
        val completedCheck: CheckBox = itemView.findViewById(R.id.habitCheck)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
        val editButton: ImageButton = itemView.findViewById(R.id.editButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {

        val view = LayoutInflater.from(context).inflate(R.layout.habit_item, parent, false)

        return HabitViewHolder(view)

    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {

        val habit = habits[position]

        holder.habitName.text = habit.name

        holder.completedCheck.isChecked = habit.completed

        //  Checkbox listener
        holder.completedCheck.setOnCheckedChangeListener { _, isChecked ->

            habit.completed = isChecked

            CoroutineScope(Dispatchers.IO).launch {

                HabitDataBase.getDatabase(context).habitDao().updateHabit(habit)

                CoroutineScope(Dispatchers.Main).launch {

                    onProgressUpdated()
                }
            }
        }

        // Delete habit
        holder.deleteButton.setOnClickListener {

            CoroutineScope(Dispatchers.IO).launch {

                HabitDataBase.getDatabase(context).habitDao().deleteHabit(habit)

                CoroutineScope(Dispatchers.Main).launch {

                    habits.removeAt(position)

                    notifyItemRemoved(position)

                    notifyItemRangeChanged(position, habits.size)

                    onProgressUpdated()
                }
            }
        }

        //  Edit habit
        holder.editButton.setOnClickListener {
            val input = EditText(context)
            input.setText(habit.name)

            AlertDialog.Builder(context)
                .setTitle("Edit Habit")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->

                    habit.name = input.text.toString()

                    CoroutineScope(Dispatchers.IO).launch {

                        HabitDataBase.getDatabase(context).habitDao().updateHabit(habit)

                        CoroutineScope(Dispatchers.Main).launch {

                            notifyItemChanged(position)

                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun getItemCount(): Int = habits.size
}
