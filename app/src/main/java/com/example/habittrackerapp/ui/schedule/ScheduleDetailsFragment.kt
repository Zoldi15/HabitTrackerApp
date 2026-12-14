package com.example.habittrackerapp.ui.schedule

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.R
import com.example.habittrackerapp.databinding.FragmentScheduleDetailsBinding

class ScheduleDetailsFragment : Fragment() {

    private var _binding: FragmentScheduleDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailsViewModel by viewModels()

    private var scheduleId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleId = arguments?.getLong("scheduleId") ?: -1L
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnDeleteSchedule.setOnClickListener {
            showDeleteConfirmationDialog()
        }

        binding.btnEditSchedule.setOnClickListener {
            val bundle = Bundle().apply {
                putLong("scheduleId", scheduleId)
            }
            findNavController().navigate(R.id.action_scheduleDetailsFragment_to_editScheduleFragment, bundle)
        }

        viewModel.schedule.observe(viewLifecycleOwner) { schedule ->
            if (schedule != null) {
                binding.tvHabitName.text = schedule.habit?.name ?: "Nincs szokás név"
                binding.tvHabitDescription.text = schedule.habit?.description ?: ""
                binding.tvTime.text = "Kezdés: ${schedule.startTime ?: "-"} | Befejezés: ${schedule.endTime ?: "-"}"
                val statusDisplay = when (schedule.status) {
                    "Completed", "Befejezett", "Befejezve" -> "Befejezett"
                    "Planned", "Tervezett" -> "Tervezett"
                    else -> schedule.status ?: "Tervezett"
                }
                binding.tvStatus.text = "Státusz: $statusDisplay"
                binding.tvNotes.text = if (!schedule.notes.isNullOrBlank()) "Megjegyzések: ${schedule.notes}" else ""
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.loadingIndicator.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.isDeleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                Toast.makeText(requireContext(), "Időbeosztás törölve.", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        if (scheduleId != -1L) {
            viewModel.loadSchedule(scheduleId)
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Időbeosztás törlése")
            .setMessage("Biztosan törölni szeretnéd ezt az időbeosztást?")
            .setPositiveButton("Törlés") { _, _ ->
                if (scheduleId != -1L) {
                    viewModel.deleteSchedule(scheduleId)
                }
            }
            .setNegativeButton("Mégse", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
