package com.example.blow_nexus.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import com.example.blow_nexus.core.di.appViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvFragmentResetPasswordBinding

class ResetPasswordFragment :
    ViewBindingFragment<TvFragmentResetPasswordBinding>(TvFragmentResetPasswordBinding::inflate) {

    private val vm: ResetPasswordViewModel by appViewModels { ResetPasswordViewModel(it.authRepository) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        b.toolbar.tvTitle.setText(R.string.reset_title)
        b.toolbar.tvSubtitle.setText(R.string.reset_subtitle)
        b.toolbar.btnBack.setOnClickListener { findNavController().popBackStack() }

        if (savedInstanceState == null) {
            b.etEmail.setText(requireArguments().getString("email", ""))
        }
        listOf(b.etEmail, b.etCode, b.etNewPassword, b.etConfirm).forEach {
            it.doAfterTextChanged { b.tvError.show(false) }
        }

        b.btnSubmit.setOnClickListener {
            it.hideKeyboard()
            vm.submit(
                b.etEmail.text.toString(), b.etCode.text.toString(),
                b.etNewPassword.text.toString(), b.etConfirm.text.toString(),
            )
        }
        b.btnBackLogin.setOnClickListener { goToLogin() }

        viewLaunch {
            vm.state.collect { s ->
                val ctx = requireContext()
                b.tilEmail.error = s.emailError?.toMessage(ctx)
                b.tilCode.error = s.codeError?.toMessage(ctx)
                b.tilNewPassword.error = s.passwordError?.toMessage(ctx)
                b.tilConfirm.error = s.confirmError?.toMessage(ctx)
                b.tvError.text = s.apiError?.toMessage(ctx)
                b.tvError.show(s.apiError != null)
                b.btnSubmit.isEnabled = !s.loading
                b.btnSubmit.setText(if (s.loading) R.string.reset_submitting else R.string.reset_submit)
            }
        }
        viewLaunch {
            vm.done.collect {
                Toast.makeText(requireContext(), R.string.reset_success, Toast.LENGTH_LONG).show()
                goToLogin()
            }
        }
    }

    private fun goToLogin() {
        findNavController().navigate(
            R.id.loginFragment, bundleOf("isAdmin" to false),
            navOptions { popUpTo(R.id.loginFragment) { inclusive = true } },
        )
    }
}
