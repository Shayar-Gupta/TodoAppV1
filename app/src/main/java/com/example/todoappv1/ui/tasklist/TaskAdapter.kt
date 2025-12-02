package com.example.todoappv1.ui.tasklist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todoappv1.R
import com.example.todoappv1.data.local.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var items: List<Task>,
    private val onItemClicked: (Task) -> Unit,
    private val onCheckboxToggled: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    fun submitList(newItems: List<Task>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxCompleted)
        private val title: TextView = itemView.findViewById(R.id.textTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.textSubtitle)
        private val dateTime: TextView = itemView.findViewById(R.id.textDateTime)

        fun bind(task: Task) {
            title.text = task.title
            subtitle.text = task.subtitle
            dateTime.text = task.dateTime.formatDateTime()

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
            if (completed) {
                textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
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

/** DateTime Formatter */
fun Long.formatDateTime(): String {
    if (this == 0L) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}
