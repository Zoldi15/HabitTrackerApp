package com.example.habittrackerapp.ui.auth

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.R
import com.example.habittrackerapp.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels()

    private var selectedImageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                binding.ivProfileImage.setImageURI(uri)
                binding.ivProfileImage.visibility = View.VISIBLE
                binding.btnChooseProfileImage.text =
                    "Profilkép változtatása"
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnChooseProfileImage.setOnClickListener {
            imagePicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        binding.btnRegister.setOnClickListener {
            binding.etRegisterPassword.error = null
            binding.etConfirmPassword.error = null

            val username = binding.etUsername.text.toString()
            val email = binding.etRegisterEmail.text.toString()
            val password = binding.etRegisterPassword.text.toString()
            val confirmPassword =
                binding.etConfirmPassword.text.toString()

            if (password != confirmPassword) {
                binding.etRegisterPassword.error = "A jelszavak nem egyeznek."
                binding.etConfirmPassword.error = "A jelszavak nem egyeznek."
                Toast.makeText(requireContext(), "A megadott jelszavak nem egyeznek.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(
                username = username,
                email = email,
                password = password,
                confirmPassword = confirmPassword,
                imageUri = selectedImageUri
            )
        }

        binding.btnLogin.setOnClickListener {
            findNavController().navigate(
                R.id.action_registerFragment_to_loginFragment
            )
        }

        observeRegisterResult()
    }

    private fun observeRegisterResult() {
        viewModel.registerResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is RegisterState.Loading -> {
                    binding.btnRegister.isEnabled = false
                    binding.btnRegister.text = "Regisztrálás..."
                }

                is RegisterState.Success -> {
                    binding.btnRegister.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        state.response.message,
                        Toast.LENGTH_LONG
                    ).show()

                    findNavController().navigate(
                        R.id.action_registerFragment_to_loginFragment
                    )
                }

                is RegisterState.Error -> {
                    binding.btnRegister.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        state.message,
                        Toast.LENGTH_LONG
                    ).show()
                }

                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
