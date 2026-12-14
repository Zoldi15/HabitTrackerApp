package com.example.habittrackerapp.ui.schedule

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.databinding.FragmentCreateScheduleBinding
import com.example.habittrackerapp.model.CreateRecurringScheduleRequest
import com.example.habittrackerapp.model.HabitResponse
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateScheduleFragment : Fragment() {

    private var _binding: FragmentCreateScheduleBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: CreateScheduleViewModel

    private var habits: List<HabitResponse> = emptyList()

    private val selectedDate: Calendar = Calendar.getInstance()
    private var startHour = 9
    private var startMinute = 0
    private var endHour = 9
    private var endMinute = 30

    private val repeatPatterns = listOf(
        "none",
        "daily",
        "weekdays",
        "weekends"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val factory = CreateScheduleViewModelFactory(requireContext())

        viewModel = ViewModelProvider(
            this,
            factory
        )[CreateScheduleViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateScheduleBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupRepeatPatternSpinner()
        updateDateButton()
        updateTimeButtons()

        setupListeners()
        setupObservers()

        viewModel.loadHabits()
    }

    private fun setupRepeatPatternSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            repeatPatterns
        )

        binding.spRepeatPattern.setAdapter(adapter)
        if (repeatPatterns.isNotEmpty()) {
            binding.spRepeatPattern.setText(repeatPatterns[0], false)
        }
    }

    private fun setupListeners() {

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnStartTime.setOnClickListener {
            showTimePicker(isStartTime = true)
        }

        binding.btnEndTime.setOnClickListener {
            showTimePicker(isStartTime = false)
        }

        binding.btnCreateSchedule.setOnClickListener {
            submitSchedule()
        }
    }

    private fun setupObservers() {

        viewModel.habits.observe(viewLifecycleOwner) { result ->
            habits = result

            val habitNames = result.map { it.name }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                habitNames
            )

            binding.spHabit.setAdapter(adapter)
            if (habitNames.isNotEmpty() && binding.spHabit.text.isNullOrBlank()) {
                binding.spHabit.setText(habitNames[0], false)
            }

            if (result.isEmpty()) {
                binding.tvError.text =
                    "Nincs még létrehozott szokás. Először hozz létre egyet."
                binding.tvError.visibility = View.VISIBLE
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility =
                if (loading) View.VISIBLE else View.GONE

            binding.btnCreateSchedule.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                binding.tvError.text = message
                binding.tvError.visibility = View.VISIBLE
            } else {
                binding.tvError.visibility = View.GONE
            }
        }

        viewModel.createdSchedule.observe(viewLifecycleOwner) { schedule ->
            if (schedule != null) {
                Toast.makeText(
                    requireContext(),
                    "Az időbeosztás sikeresen létrejött.",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                selectedDate.set(
                    year,
                    month,
                    day
                )

                updateDateButton()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(isStartTime: Boolean) {

        val hour = if (isStartTime) startHour else endHour
        val minute = if (isStartTime) startMinute else endMinute

        TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->

                if (isStartTime) {
                    startHour = selectedHour
                    startMinute = selectedMinute
                } else {
                    endHour = selectedHour
                    endMinute = selectedMinute
                }

                updateTimeButtons()
            },
            hour,
            minute,
            true
        ).show()
    }

    private fun updateDateButton() {
        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        binding.btnDate.text = dateFormat.format(
            selectedDate.time
        )
    }

    private fun updateTimeButtons() {

        binding.btnStartTime.text = String.format(
            Locale.getDefault(),
            "%02d:%02d",
            startHour,
            startMinute
        )

        binding.btnEndTime.text = String.format(
            Locale.getDefault(),
            "%02d:%02d",
            endHour,
            endMinute
        )
    }

    private fun createDateTime(
        hour: Int,
        minute: Int
    ): Calendar {

        return (selectedDate.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun formatUtc(calendar: Calendar): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        return String.format(
            Locale.US,
            "%04d-%02d-%02dT%02d:%02d:00.000Z",
            year,
            month,
            day,
            hour,
            minute
        )
    }

    private fun submitSchedule() {

        if (habits.isEmpty()) {
            binding.tvError.text =
                "Először hozz létre legalább egy szokást."
            binding.tvError.visibility = View.VISIBLE
            return
        }

        val selectedHabitName = binding.spHabit.text.toString().trim()
        val selectedHabit = habits.find { it.name == selectedHabitName }

        if (selectedHabit == null) {
            binding.tvError.text = "Válassz egy szokást."
            binding.tvError.visibility = View.VISIBLE
            return
        }

        val repeatDays = binding.etRepeatDays.text
            .toString()
            .toIntOrNull()

        if (repeatDays == null || repeatDays <= 0) {
            binding.etRepeatDays.error =
                "Adj meg egy pozitív napértéket."
            return
        }

        val startCalendar = createDateTime(
            startHour,
            startMinute
        )

        val endCalendar = createDateTime(
            endHour,
            endMinute
        )

        val durationMillis =
            endCalendar.timeInMillis - startCalendar.timeInMillis

        if (durationMillis <= 0) {
            binding.tvError.text =
                "A befejezési időnek későbbinek kell lennie a kezdési időnél."
            binding.tvError.visibility = View.VISIBLE
            return
        }

        val durationMinutes = (
                durationMillis / 60000
                ).toInt()

        val selectedPattern = binding.spRepeatPattern.text.toString().trim().ifBlank { "daily" }

        val notes = binding.etNotes.text
            .toString()
            .trim()
            .ifBlank { null }

        val request = CreateRecurringScheduleRequest(
            habitId = selectedHabit.id,
            startTime = formatUtc(startCalendar),
            endTime = formatUtc(endCalendar),
            durationMinutes = durationMinutes,
            repeatPattern = selectedPattern,
            repeatDays = repeatDays,
            isCustom = true,
            participantIds = emptyList(),
            notes = notes
        )

        viewModel.createSchedule(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
