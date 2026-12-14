package com.example.habittrackerapp.ui.habit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.databinding.FragmentAddHabitBinding
import com.example.habittrackerapp.model.CreateHabitRequest
import com.example.habittrackerapp.model.HabitCategory

class AddHabitFragment : Fragment() {

    private var _binding: FragmentAddHabitBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AddHabitViewModel

    private var categories: List<HabitCategory> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val factory = AddHabitViewModelFactory(requireContext())

        viewModel = ViewModelProvider(
            this,
            factory
        )[AddHabitViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddHabitBinding.inflate(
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

        setupObservers()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnCreateHabit.setOnClickListener {
            submitHabit()
        }

        viewModel.loadCategories()
    }

    private fun setupObservers() {

        viewModel.categories.observe(viewLifecycleOwner) { result ->
            categories = result

            val categoryNames = result.map { it.name }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                categoryNames
            )

            binding.spCategory.setAdapter(adapter)
            if (categoryNames.isNotEmpty() && binding.spCategory.text.isNullOrBlank()) {
                binding.spCategory.setText(categoryNames[0], false)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility =
                if (loading) View.VISIBLE else View.GONE

            binding.btnCreateHabit.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                binding.tvError.text = message
                binding.tvError.visibility = View.VISIBLE
            } else {
                binding.tvError.visibility = View.GONE
            }
        }

        viewModel.createdHabit.observe(viewLifecycleOwner) { habit ->
            if (habit != null) {
                Toast.makeText(
                    requireContext(),
                    "A szokás sikeresen létrejött.",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().popBackStack()
            }
        }
    }

    private fun submitHabit() {

        val name = binding.etHabitName.text
            .toString()
            .trim()

        val descriptionText = binding.etDescription.text
            .toString()
            .trim()

        val description = descriptionText.ifBlank { null }

        val goal = binding.etGoal.text
            .toString()
            .trim()

        if (name.isBlank()) {
            binding.etHabitName.error = "Add meg a szokás nevét."
            return
        }

        if (goal.isBlank()) {
            binding.etGoal.error = "Add meg a szokás célját."
            return
        }

        if (categories.isEmpty()) {
            binding.tvError.text = "A kategóriák még nem érhetők el."
            binding.tvError.visibility = View.VISIBLE
            return
        }

        val selectedCategoryName = binding.spCategory.text.toString().trim()
        val selectedCategory = categories.find { it.name == selectedCategoryName }

        if (selectedCategory == null) {
            binding.tvError.text = "Válassz kategóriát."
            binding.tvError.visibility = View.VISIBLE
            return
        }

        val request = CreateHabitRequest(
            name = name,
            description = description,
            categoryId = selectedCategory.id,
            goal = goal
        )

        viewModel.createHabit(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
