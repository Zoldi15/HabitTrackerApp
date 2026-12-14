package com.example.habittrackerapp.ui.profile

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.habittrackerapp.R
import com.example.habittrackerapp.databinding.FragmentProfileBinding
import com.example.habittrackerapp.utils.ImageUtils
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var habitAdapter: ProfileHabitAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        setupObservers()

        viewModel.loadProfileData()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfileData()
    }

    private fun setupRecyclerView() {
        habitAdapter = ProfileHabitAdapter()
        binding.rvUserHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = habitAdapter
        }
    }

    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }

        binding.btnAddHabit.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_addHabitFragment)
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun setupObservers() {
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.tvUsername.text = profile.username ?: "Névtelen felhasználó"
                binding.tvEmail.text = profile.email
                binding.tvDescription.text = profile.description ?: ""
                lifecycleScope.launch {
                    ImageUtils.loadProfileImage(
                        binding.ivProfileImage,
                        profile.profileImageUrl,
                        profile.profileImageBase64
                    )
                }
            }
        }

        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            habitAdapter.submitList(habits)
            binding.tvEmptyHabits.visibility = if (habits.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoggedOut.observe(viewLifecycleOwner) { loggedOut ->
            if (loggedOut) {
                Toast.makeText(requireContext(), "Sikeres kijelentkezés.", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
            }
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Kijelentkezés")
            .setMessage("Biztosan ki szeretnél jelentkezni?")
            .setPositiveButton("Kijelentkezés") { _, _ ->
                viewModel.logout()
            }
            .setNegativeButton("Mégse", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
