package com.elitefairway.golf.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.FragmentLoginBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.Validators
import com.elitefairway.golf.util.hide
import com.elitefairway.golf.util.show
import com.elitefairway.golf.util.snackbar

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels { viewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() = with(binding) {
        loginButton.setOnClickListener { attemptLogin() }
        goRegisterText.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
        forgotPasswordButton.setOnClickListener {
            root.snackbar(getString(R.string.forgot_password))
        }
    }

    private fun attemptLogin() = with(binding) {
        emailInputLayout.error = null
        passwordInputLayout.error = null

        val email = emailEditText.text?.toString()?.trim().orEmpty()
        val password = passwordEditText.text?.toString().orEmpty()

        if (!Validators.isValidEmail(email)) {
            emailInputLayout.error = getString(R.string.error_email_invalid)
            return
        }
        if (password.isEmpty()) {
            passwordInputLayout.error = getString(R.string.error_password_required)
            return
        }
        viewModel.login(email, password)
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
                    binding.root.snackbar(getString(R.string.error_invalid_credentials))
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) = with(binding) {
        if (loading) progressBar.show() else progressBar.hide()
        loginButton.isEnabled = !loading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
