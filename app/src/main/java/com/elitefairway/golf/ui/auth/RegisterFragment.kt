package com.elitefairway.golf.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.FragmentRegisterBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.Validators
import com.elitefairway.golf.util.hide
import com.elitefairway.golf.util.show
import com.elitefairway.golf.util.snackbar

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels { viewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.registerButton.setOnClickListener { attemptRegister() }
        binding.goLoginText.setOnClickListener { findNavController().popBackStack() }
        observeViewModel()
    }

    private fun attemptRegister() = with(binding) {
        nameInputLayout.error = null
        emailInputLayout.error = null
        passwordInputLayout.error = null
        confirmPasswordInputLayout.error = null

        val name = nameEditText.text?.toString()?.trim().orEmpty()
        val email = emailEditText.text?.toString()?.trim().orEmpty()
        val password = passwordEditText.text?.toString().orEmpty()
        val confirm = confirmPasswordEditText.text?.toString().orEmpty()

        when {
            name.isEmpty() -> nameInputLayout.error = getString(R.string.error_name_required)
            !Validators.isValidEmail(email) ->
                emailInputLayout.error = getString(R.string.error_email_invalid)
            !Validators.isValidPassword(password) ->
                passwordInputLayout.error = getString(R.string.error_password_short)
            password != confirm ->
                confirmPasswordInputLayout.error = getString(R.string.error_password_mismatch)
            else -> viewModel.register(name, email, password)
        }
    }

    private fun observeViewModel() {
        viewModel.authResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> {
                    setLoading(false)
                    (requireActivity() as AuthActivity).navigateToMain()
                }
                is Resource.Error -> {
                    setLoading(false)
                    binding.emailInputLayout.error = getString(R.string.error_email_taken)
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) = with(binding) {
        if (loading) progressBar.show() else progressBar.hide()
        registerButton.isEnabled = !loading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
