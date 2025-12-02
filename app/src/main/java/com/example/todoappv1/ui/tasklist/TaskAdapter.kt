package com.example.todoappv1.ui.tasklist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todoappv1.R
import com.example.todoappv1.data.local.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onItemClicked: (Task) -> Unit,
    private val onCheckboxToggled: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DiffCallback) {

    object DiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem == newItem
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxCompleted)
        private val title: TextView = itemView.findViewById(R.id.textTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.textSubtitle)
        private val dateTime: TextView = itemView.findViewById(R.id.textDateTime)

        fun bind(task: Task) {
            title.text = task.title
            subtitle.text = task.subtitle
            dateTime.text = task.dateTime.toReadableDateTime()

            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = task.isCompleted

            applyStrike(title, task.isCompleted)
            applyStrike(subtitle, task.isCompleted)

            checkBox.setOnCheckedChangeListener { _, _ ->
                onCheckboxToggled(task)
            }

            itemView.setOnClickListener {
                onItemClicked(task)
            }
        }

        private fun applyStrike(textView: TextView, completed: Boolean) {
            textView.paintFlags = if (completed) {
                textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

/** Efficient date formatting with shared formatter */
private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

fun Long.toReadableDateTime(): String {
    if (this == 0L) return ""
    return dateFormat.format(Date(this))
}
