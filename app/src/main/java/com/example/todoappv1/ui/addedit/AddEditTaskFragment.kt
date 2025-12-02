package com.example.todoappv1.ui.addedit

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

class AddEditTaskFragment : Fragment() {

    private var _binding: FragmentAddEditTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private var taskId: Int? = null
    private var currentTask: Task? = null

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        setHasOptionsMenu(true)

        binding.toolbar.title = if (taskId == null) {
            getString(R.string.add_task)
        } else {
            getString(R.string.edit_task)
        }
        binding.toolbar.inflateMenu(R.menu.menu_add_edit_task)
        binding.toolbar.setNavigationIcon(R.drawable.ic_close_24)
        binding.toolbar.setNavigationOnClickListener { closeFragment() }
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_delete -> {
                    deleteTask()
                    true
                }
                else -> false
            }
        }

        binding.buttonSave.setOnClickListener {
            saveTask()
        }

        // if editing, load the task
        taskId?.let { id ->
            viewModel.loadTask(id).observe(viewLifecycleOwner) { task ->
                if (task != null) {
                    currentTask = task
                    binding.editTitle.setText(task.title)
                }
            }
        }
    }

    private fun saveTask() {
        val title = binding.editTitle.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Title is required", Toast.LENGTH_SHORT).show()
            return
        }

        val existing = currentTask
        if (existing == null) {
            // new task
            viewModel.addTask(title)
        } else {
            val updated = existing.copy(
                title = title,
                isCompleted = existing.isCompleted
            )
            viewModel.updateTask(updated)

        }
        closeFragment()   // Fragment 2 closes and Fragment 1 list will auto-update via LiveData
    }

    private fun deleteTask() {
        val existing = currentTask
        if (existing != null) {
            viewModel.deleteTask(existing)
            closeFragment()
        } else {
            Toast.makeText(requireContext(), "Nothing to delete", Toast.LENGTH_SHORT).show()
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