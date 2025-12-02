package com.example.todoappv1.ui.tasklist

import android.annotation.SuppressLint
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todoappv1.R
import com.example.todoappv1.data.local.Task

class TaskAdapter(
    private var items: List<Task>,
    private val onItemClicked: (Task) -> Unit,
    private val onCheckboxToggled: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newItems: List<Task>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxCompleted)
        private val title: TextView = itemView.findViewById(R.id.textTitle)

        fun bind(task: Task) {
            title.text = task.title

            // 1. Remove listener BEFORE binding
            checkBox.setOnCheckedChangeListener(null)

            // 2. Bind checkbox
            checkBox.isChecked = task.isCompleted

            // 3. Bind strikethrough
            if (task.isCompleted) {
                title.paintFlags = title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                title.paintFlags = title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // 4. Listen for new toggles
            checkBox.setOnCheckedChangeListener { _, _ ->
                onCheckboxToggled(task)
            }

            // 5. Click opens edit screen
            itemView.setOnClickListener {
                onItemClicked(task)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(items[position])
    }
}