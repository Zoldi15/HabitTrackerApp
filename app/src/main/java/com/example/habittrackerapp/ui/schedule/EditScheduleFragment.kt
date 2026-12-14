package com.example.habittrackerapp.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.databinding.FragmentEditScheduleBinding

class EditScheduleFragment : Fragment() {

    private var _binding: FragmentEditScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditScheduleViewModel by viewModels()

    private var scheduleId: Long = -1L
    private val statuses = listOf("Tervezett", "Befejezett")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleId = arguments?.getLong("scheduleId") ?: -1L
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statuses)
        binding.spStatus.setAdapter(adapter)
        if (statuses.isNotEmpty() && binding.spStatus.text.isNullOrBlank()) {
            binding.spStatus.setText(statuses[0], false)
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSaveSchedule.setOnClickListener {
            val rawStatus = binding.spStatus.text.toString().trim().ifBlank { null }
            val selectedStatus = when (rawStatus) {
                "Befejezett", "Befejezve" -> "Completed"
                "Tervezett" -> "Planned"
                else -> rawStatus
            }
            val duration = binding.etDuration.text.toString().toIntOrNull()
            val notes = binding.etNotes.text.toString().trim().ifBlank { null }

            if (scheduleId != -1L) {
                viewModel.updateSchedule(scheduleId, selectedStatus, duration, notes)
            }
        }

        viewModel.schedule.observe(viewLifecycleOwner) { schedule ->
            if (schedule != null) {
                val displayStatus = when (schedule.status) {
                    "Completed", "Befejezett", "Befejezve" -> "Befejezett"
                    "Planned", "Tervezett" -> "Tervezett"
                    else -> schedule.status ?: "Tervezett"
                }
                binding.spStatus.setText(displayStatus, false)

                binding.etDuration.setText(schedule.durationMinutes?.toString() ?: "")
                binding.etNotes.setText(schedule.notes ?: "")
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.loadingIndicator.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSaveSchedule.isEnabled = !loading
        }

        viewModel.isUpdated.observe(viewLifecycleOwner) { updated ->
            if (updated) {
                Toast.makeText(requireContext(), "Időbeosztás frissítve.", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { err ->
            if (!err.isNullOrBlank()) {
                Toast.makeText(requireContext(), err, Toast.LENGTH_SHORT).show()
            }
        }

        if (scheduleId != -1L) {
            viewModel.loadSchedule(scheduleId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
