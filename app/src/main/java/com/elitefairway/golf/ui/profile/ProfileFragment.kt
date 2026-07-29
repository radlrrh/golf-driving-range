package com.elitefairway.golf.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.User
import com.elitefairway.golf.databinding.DialogEditProfileBinding
import com.elitefairway.golf.databinding.FragmentProfileBinding
import com.elitefairway.golf.di.viewModelFactory
import com.elitefairway.golf.ui.auth.AuthActivity
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.Validators
import com.elitefairway.golf.util.snackbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels { viewModelFactory() }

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
        setupMenuItems()
        setupToolbarMenu()
        binding.logoutButton.setOnClickListener { confirmLogout() }

        viewModel.user.observe(viewLifecycleOwner) { user -> user?.let { bindUser(it) } }
        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Success -> binding.root.snackbar(getString(R.string.profile_updated))
                is Resource.Error -> binding.root.snackbar(getString(R.string.error_email_taken))
                else -> Unit
            }
            if (result != null && result !is Resource.Loading) viewModel.consumeUpdateResult()
        }
    }

    private fun bindUser(user: User) = with(binding) {
        profileName.text = user.fullName
        profileEmail.text = user.email
        membershipText.text = user.membershipTier
    }

    private fun setupMenuItems() = with(binding) {
        menuEditProfile.menuIcon.setImageResource(R.drawable.ic_edit)
        menuEditProfile.menuLabel.setText(R.string.edit_profile)
        menuEditProfile.root.setOnClickListener { showEditProfileDialog() }

        menuHistory.menuIcon.setImageResource(R.drawable.ic_history)
        menuHistory.menuLabel.setText(R.string.riwayat_booking)
        menuHistory.root.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_riwayat)
        }

        menuHelp.menuIcon.setImageResource(R.drawable.ic_help)
        menuHelp.menuLabel.setText(R.string.help)
        menuHelp.root.setOnClickListener { root.snackbar(getString(R.string.help)) }

        menuAbout.menuIcon.setImageResource(R.drawable.ic_info)
        menuAbout.menuLabel.setText(R.string.about_app)
        menuAbout.root.setOnClickListener { showAboutDialog() }
    }

    private fun setupToolbarMenu() {
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit_profile -> {
                    showEditProfileDialog(); true
                }
                R.id.action_logout -> {
                    confirmLogout(); true
                }
                else -> false
            }
        }
    }

    private fun showEditProfileDialog() {
        val user = viewModel.user.value ?: return
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialogBinding.editNameEditText.setText(user.fullName)
        dialogBinding.editEmailEditText.setText(user.email)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_profile)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                dialogBinding.editNameLayout.error = null
                dialogBinding.editEmailLayout.error = null
                val name = dialogBinding.editNameEditText.text?.toString()?.trim().orEmpty()
                val email = dialogBinding.editEmailEditText.text?.toString()?.trim().orEmpty()
                when {
                    name.isEmpty() -> dialogBinding.editNameLayout.error =
                        getString(R.string.error_name_required)
                    !Validators.isValidEmail(email) -> dialogBinding.editEmailLayout.error =
                        getString(R.string.error_email_invalid)
                    else -> {
                        viewModel.updateProfile(name, email)
                        dialog.dismiss()
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.about_app)
            .setMessage(R.string.about_message)
            .setIcon(R.drawable.ic_info)
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ -> performLogout() }
            .show()
    }

    private fun performLogout() {
        viewModel.logout()
        startActivity(Intent(requireContext(), AuthActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
