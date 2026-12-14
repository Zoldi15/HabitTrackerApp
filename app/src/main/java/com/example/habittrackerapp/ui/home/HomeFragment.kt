package com.example.habittrackerapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.habittrackerapp.R
import com.example.habittrackerapp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: HomeViewModel
    private lateinit var scheduleAdapter: HomeScheduleAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(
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

        viewModel = ViewModelProvider(
            this,
            HomeViewModelFactory(requireContext())
        )[HomeViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        setupObservers()
        loadTodaySchedule()
    }

    override fun onResume() {
        super.onResume()

        if (::viewModel.isInitialized) {
            loadTodaySchedule()
        }
    }

    private fun setupRecyclerView() {
        scheduleAdapter = HomeScheduleAdapter(
            onItemClick = { schedule ->
                val bundle = Bundle().apply {
                    putLong("scheduleId", schedule.id)
                }
                findNavController().navigate(
                    R.id.action_homeFragment_to_scheduleDetailsFragment,
                    bundle
                )
            },
            onCompleteClick = { schedule ->
                viewModel.markScheduleCompleted(schedule.id)
            }
        )

        binding.rvSchedules.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = scheduleAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {
        binding.btnCreateSchedule.setOnClickListener {
            findNavController().navigate(
                R.id.action_homeFragment_to_createScheduleFragment
            )
        }
    }

    private fun setupObservers() {

        viewModel.schedules.observe(viewLifecycleOwner) { schedules ->
            scheduleAdapter.submitList(schedules)

            binding.tvEmpty.visibility =
                if (schedules.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                binding.tvError.text = message
                binding.tvError.visibility = View.VISIBLE
            } else {
                binding.tvError.visibility = View.GONE
            }
        }
    }

    private fun loadTodaySchedule() {
        val today = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        ).format(java.util.Date())

        viewModel.getScheduleByDay(today)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
