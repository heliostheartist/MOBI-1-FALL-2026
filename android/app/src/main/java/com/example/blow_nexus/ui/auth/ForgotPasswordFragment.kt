package com.example.blow_nexus.ui.auth

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import com.example.blow_nexus.core.di.appViewModels
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvFragmentForgotPasswordBinding

class ForgotPasswordFragment :
    ViewBindingFragment<TvFragmentForgotPasswordBinding>(TvFragmentForgotPasswordBinding::inflate) {

    private val vm: ForgotPasswordViewModel by appViewModels { ForgotPasswordViewModel(it.authRepository) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        b.toolbar.tvTitle.setText(R.string.forgot_title)
        b.toolbar.tvSubtitle.setText(R.string.forgot_subtitle)
        b.toolbar.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.etEmail.doAfterTextChanged { b.tilEmail.error = null }

        b.btnSend.setOnClickListener {
            it.hideKeyboard()
            vm.send(b.etEmail.text.toString())
        }
        b.btnEnterCode.setOnClickListener {
            findNavController().navigate(
                R.id.resetPasswordFragment, bundleOf("email" to b.etEmail.text.toString().trim()),
            )
        }
        b.btnBackLogin.setOnClickListener { findNavController().popBackStack() }

        viewLaunch {
            vm.state.collect { s ->
                val ctx = requireContext()
                b.tilEmail.error = s.emailError?.toMessage(ctx)
                b.tvError.text = s.apiError?.toMessage(ctx)
                b.tvError.show(s.apiError != null)
                b.btnSend.isEnabled = !s.loading && s.cooldown == 0
                b.btnSend.text = when {
                    s.loading -> getString(R.string.forgot_sending)
                    s.cooldown > 0 -> getString(R.string.forgot_resend_wait, s.cooldown)
                    s.sent -> getString(R.string.forgot_resend)
                    else -> getString(R.string.forgot_send)
                }
                b.tvInfo.setText(if (s.sent) R.string.forgot_sent_info else R.string.forgot_info)
                b.btnEnterCode.show(s.sent)
            }
        }
    }
}
