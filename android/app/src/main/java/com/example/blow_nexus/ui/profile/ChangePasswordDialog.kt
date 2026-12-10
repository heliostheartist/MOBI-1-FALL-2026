package com.example.blow_nexus.ui.profile

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.widget.doAfterTextChanged
import com.example.blow_nexus.core.di.appViewModels
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvDialogChangePasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ChangePasswordDialog : AppCompatDialogFragment() {

    private val vm: ChangePasswordViewModel by appViewModels { ChangePasswordViewModel(it.authRepository) }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val b = TvDialogChangePasswordBinding.inflate(layoutInflater)
        b.btnCancel.setOnClickListener { dismiss() }
        listOf(b.etOld, b.etNew, b.etConfirm).forEach { it.doAfterTextChanged { b.tvError.show(false) } }
        b.btnSave.setOnClickListener {
            it.hideKeyboard()
            vm.submit(b.etOld.text.toString(), b.etNew.text.toString(), b.etConfirm.text.toString())
        }

        launchWhenStarted {
            vm.state.collect { s ->
                val ctx = requireContext()
                b.tilOld.error = s.oldError?.toMessage(ctx)
                b.tilNew.error = s.newError?.toMessage(ctx)
                b.tilConfirm.error = s.confirmError?.toMessage(ctx)
                b.tvError.text = s.apiError?.toMessage(ctx)
                b.tvError.show(s.apiError != null)
                b.btnSave.isEnabled = !s.loading
                b.btnSave.setText(if (s.loading) R.string.saving else R.string.save)
            }
        }
        launchWhenStarted {
            vm.done.collect {
                Toast.makeText(requireContext(), R.string.change_pw_success, Toast.LENGTH_LONG).show()
                dismiss()
            }
        }
        return MaterialAlertDialogBuilder(requireContext()).setView(b.root).create()
    }

    companion object { const val TAG = "ChangePasswordDialog" }
}
