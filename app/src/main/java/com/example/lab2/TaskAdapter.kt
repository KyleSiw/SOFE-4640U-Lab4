package com.example.lab2

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private var tasks: List<Task>,
    private val onItemClick: (Task) -> Unit = {}
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: CardView = itemView.findViewById(R.id.taskCard)
        val title: TextView = itemView.findViewById(R.id.taskTitle)
        val date: TextView = itemView.findViewById(R.id.taskDate)
        val body: TextView = itemView.findViewById(R.id.taskBody)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.title.text = task.name
        holder.body.text = task.noteBody

        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        holder.date.text = sdf.format(Date(task.date))

        val colorHex = when (task.color) {
            "Red" -> "#FFCDD2"
            "Blue" -> "#BBDEFB"
            "Green" -> "#C8E6C9"
            "Yellow" -> "#FFF9C4"
            "Purple" -> "#E1BEE7"
            else -> "#FFFFFF"
        }
        holder.card.setCardBackgroundColor(Color.parseColor(colorHex))

        holder.card.setOnClickListener {
            onItemClick(task)
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateList(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}
