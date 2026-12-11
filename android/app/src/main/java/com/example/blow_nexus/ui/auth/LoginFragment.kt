package com.example.blow_nexus.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import com.example.blow_nexus.MainActivity
import com.example.blow_nexus.core.di.appViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvFragmentLoginBinding

/** Dùng chung cho màn 02 (thành viên) và QT-09 (ban chủ nhiệm) qua đối số isAdmin. */
class LoginFragment : ViewBindingFragment<TvFragmentLoginBinding>(TvFragmentLoginBinding::inflate) {

    private val vm: LoginViewModel by appViewModels { LoginViewModel(it.authRepository) }
    private val isAdmin get() = requireArguments().getBoolean("isAdmin", false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        val admin = isAdmin

        b.toolbar.tvTitle.setText(if (admin) R.string.admin_title else R.string.login_title)
        b.toolbar.tvSubtitle.setText(if (admin) R.string.admin_subtitle else R.string.login_subtitle)
        b.toolbar.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.tvHeadline.setText(if (admin) R.string.admin_headline else R.string.login_headline)
        b.btnLogin.setText(if (admin) R.string.admin_button else R.string.login_button)
        b.tvInfo.setText(if (admin) R.string.admin_info else R.string.login_info)
        b.btnSwitch.setText(if (admin) R.string.admin_switch_member else R.string.login_switch_admin)

        b.etEmail.doAfterTextChanged { b.tilEmail.error = null; b.tvError.show(false) }
        b.etPassword.doAfterTextChanged { b.tilPassword.error = null; b.tvError.show(false) }

        b.btnLogin.setOnClickListener {
            it.hideKeyboard()
            vm.submit(b.etEmail.text.toString(), b.etPassword.text.toString(), admin)
        }
        b.tvForgot.setOnClickListener { findNavController().navigate(R.id.forgotPasswordFragment) }
        b.btnSwitch.setOnClickListener {
            findNavController().navigate(
                R.id.loginFragment, bundleOf("isAdmin" to !admin),
                navOptions { popUpTo(R.id.loginFragment) { inclusive = true } },
            )
        }

        viewLaunch {
            vm.state.collect { s ->
                b.btnLogin.isEnabled = !s.loading
                b.btnLogin.setText(
                    if (s.loading) R.string.logging_in else if (admin) R.string.admin_button else R.string.login_button
                )
                b.tilEmail.error = s.emailError?.toMessage(requireContext())
                b.tilPassword.error = s.passwordError?.toMessage(requireContext())
                b.tvError.text = s.apiError?.toMessage(requireContext())
                b.tvError.show(s.apiError != null)
            }
        }
        viewLaunch {
            vm.events.collect { e ->
                if (e is LoginEvent.Success) {
                    if (e.admin) {
                        val intent = Intent(requireContext(), MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        findNavController().navigate(
                            R.id.homeFragment, null, navOptions { popUpTo(R.id.nav_graph) { inclusive = true } },
                        )
                    }
                }
            }
        }
    }
}
