package com.example.todoappv1.ui.addedit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.todoappv1.R
import com.example.todoappv1.data.local.Task
import com.example.todoappv1.databinding.FragmentAddEditTaskBinding
import com.example.todoappv1.ui.viewmodel.TaskViewModel
import java.util.*

class AddEditTaskFragment : Fragment() {

    private var _binding: FragmentAddEditTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private var taskId: Int? = null
    private var currentTask: Task? = null
    private var selectedDateTime: Long = 0L

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: Int?): AddEditTaskFragment {
            val fragment = AddEditTaskFragment()
            val args = Bundle()
            if (taskId != null) args.putInt(ARG_TASK_ID, taskId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = arguments?.getInt(ARG_TASK_ID)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        binding.toolbar.title = if (taskId == null) "Add Task" else "Edit Task"
        binding.toolbar.inflateMenu(R.menu.menu_add_edit_task)
        binding.toolbar.setNavigationIcon(R.drawable.ic_close_24)
        binding.toolbar.setNavigationOnClickListener { closeFragment() }
        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_delete -> {
                    deleteTask()
                    true
                }
                else -> false
            }
        }

        binding.editDate.setOnClickListener { pickDate() }
        binding.editTime.setOnClickListener { pickTime() }

        taskId?.let { id ->
            viewModel.loadTask(id).observe(viewLifecycleOwner) { task ->
                if (task != null) {
                    currentTask = task
                    binding.editTitle.setText(task.title)
                    binding.editSubtitle.setText(task.subtitle)
                    selectedDateTime = task.dateTime

                    binding.editDate.setText(task.dateTime.formatDate())
                    binding.editTime.setText(task.dateTime.formatTime())
                }
            }
        }

        binding.buttonSave.setOnClickListener {
            saveTask()
        }
    }

    private fun pickDate() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                val c = Calendar.getInstance()
                c.set(y, m, d)
                selectedDateTime = c.timeInMillis
                binding.editDate.setText(selectedDateTime.formatDate())
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun pickTime() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, h, min ->
                val c = Calendar.getInstance()
                c.timeInMillis = selectedDateTime
                c.set(Calendar.HOUR_OF_DAY, h)
                c.set(Calendar.MINUTE, min)
                selectedDateTime = c.timeInMillis

                binding.editTime.setText(selectedDateTime.formatTime())
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun saveTask() {
        val title = binding.editTitle.text.toString().trim()
        val subtitle = binding.editSubtitle.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Title is required", Toast.LENGTH_SHORT).show()
            return
        }

        val existing = currentTask
        if (existing == null) {
            viewModel.addTask(title, subtitle, selectedDateTime)
        } else {
            val updated = existing.copy(
                title = title,
                subtitle = subtitle,
                dateTime = selectedDateTime,
                isCompleted = existing.isCompleted
            )
            viewModel.updateTask(updated)
        }

        closeFragment()
    }

    private fun deleteTask() {
        currentTask?.let {
            viewModel.deleteTask(it)
            closeFragment()
        }
    }

    private fun closeFragment() {
        requireActivity().supportFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/** DateTime helpers */
fun Long.formatDate(): String {
    if (this == 0L) return ""
    val cal = Calendar.getInstance().apply { timeInMillis = this@formatDate }
    return "%02d/%02d/%04d".format(
        cal.get(Calendar.DAY_OF_MONTH),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.YEAR)
    )
}

fun Long.formatTime(): String {
    if (this == 0L) return ""
    val cal = Calendar.getInstance().apply { timeInMillis = this@formatTime }
    return "%02d:%02d".format(
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE)
    )
}
