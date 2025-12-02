package com.example.todoappv1.ui.tasklist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoappv1.R
import com.example.todoappv1.data.local.Task
import com.example.todoappv1.databinding.FragmentTaskListBinding
import com.example.todoappv1.ui.addedit.AddEditTaskFragment
import com.example.todoappv1.ui.tasklist.TaskAdapter
import com.example.todoappv1.ui.viewmodel.TaskViewModel

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = TaskAdapter(
            items = emptyList(),
            onItemClicked = { task -> openEditTask(task) },
            onCheckboxToggled = { task -> viewModel.toggleCompleted(task) }
        )

        binding.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerTasks.adapter = adapter

        binding.fabAddTask.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddEditTaskFragment.Companion.newInstance(null))
                .addToBackStack(null)
                .commit()
        }

        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)
        }
    }

    private fun openEditTask(task: Task) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, AddEditTaskFragment.Companion.newInstance(task.id))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}