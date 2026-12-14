
package com.example.habittrackerapp.ui.auth

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.habittrackerapp.R
import com.example.habittrackerapp.databinding.FragmentLoginBinding
import com.example.habittrackerapp.utils.SessionManager

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(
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

        binding.btnLogin.setOnClickListener {

            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Both email and password are required.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            Log.d("LoginFragment", "Email entered: $email")

            viewModel.login(email, password)
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(
                R.id.action_loginFragment_to_registerFragment
            )
        }

        observeLoginResult()
    }

    private fun observeLoginResult() {
        viewModel.loginResult.observe(viewLifecycleOwner) { state ->

            when (state) {

                is LoginState.Loading -> {
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = "Bejelentkezés folyamatban..."
                }

                is LoginState.Success -> {
                    binding.btnLogin.isEnabled = true

                    val authResponse = state.response

                    val sessionManager = SessionManager(
                        requireContext().applicationContext
                    )

                    sessionManager.saveTokens(
                        authResponse.tokens.accessToken,
                        authResponse.tokens.refreshToken
                    )

                    Toast.makeText(
                        requireContext(),
                        "Szia, ${authResponse.user.profile.username}!",
                        Toast.LENGTH_LONG
                    ).show()

                    findNavController().navigate(
                        R.id.action_loginFragment_to_homeFragment
                    )
                }

                is LoginState.Error -> {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Bejelentkezés"

                    Toast.makeText(
                        requireContext(),
                        "Bejelentkezés sikertelen: ${state.message}",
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
