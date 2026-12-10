package com.example.blow_nexus.ui.profile

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.widget.doAfterTextChanged
import com.example.blow_nexus.core.di.appViewModels
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvDialogEditProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class EditProfileDialog : AppCompatDialogFragment() {

    private val vm: EditProfileViewModel by appViewModels { EditProfileViewModel(it.profileRepository) }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val b = TvDialogEditProfileBinding.inflate(layoutInflater)
        if (savedInstanceState == null) b.etPhone.setText(requireArguments().getString(ARG_PHONE, ""))
        b.btnCancel.setOnClickListener { dismiss() }
        b.etPhone.doAfterTextChanged { b.tvError.show(false) }
        b.btnSave.setOnClickListener {
            it.hideKeyboard()
            vm.submit(b.etPhone.text.toString())
        }

        launchWhenStarted {
            vm.state.collect { s ->
                val ctx = requireContext()
                b.tilPhone.error = s.phoneError?.toMessage(ctx)
                b.tvError.text = s.apiError?.toMessage(ctx)
                b.tvError.show(s.apiError != null)
                b.btnSave.isEnabled = !s.loading
                b.btnSave.setText(if (s.loading) R.string.saving else R.string.save)
            }
        }
        launchWhenStarted {
            vm.done.collect {
                Toast.makeText(requireContext(), R.string.edit_success, Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }
        return MaterialAlertDialogBuilder(requireContext()).setView(b.root).create()
    }

    companion object {
        const val TAG = "EditProfileDialog"
        private const val ARG_PHONE = "phone"
        fun newInstance(phone: String?) = EditProfileDialog().apply {
            arguments = Bundle().apply { putString(ARG_PHONE, phone.orEmpty()) }
        }
    }
}
