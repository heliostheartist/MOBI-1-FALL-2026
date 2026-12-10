package com.example.blow_nexus.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.logic.Validators
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.QtFragmentLockAccountBinding

/**
 * QT-21: Khóa tài khoản (UI với dữ liệu giả, task L15).
 * Chưa gọi API: khi nối thật sẽ gọi PATCH /members/{id}/status với { status: "locked", reason }.
 */
class LockAccountFragment :
    ViewBindingFragment<QtFragmentLockAccountBinding>(QtFragmentLockAccountBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        val args = requireArguments()
        b.toolbar.tvTitle.setText(R.string.lock_title)
        b.toolbar.tvSubtitle.setText(R.string.lock_subtitle)
        b.toolbar.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.tvMemberName.text = args.getString("memberName")
        b.tvMemberMeta.text = args.getString("memberMeta")

        b.etReason.doAfterTextChanged { b.tvReasonError.show(false) }
        b.btnCancel.setOnClickListener { findNavController().popBackStack() }
        b.btnConfirm.setOnClickListener {
            it.hideKeyboard()
            val err = Validators.lockReason(b.etReason.text.toString())
            if (err != null) {
                b.tvReasonError.text = err.toMessage(requireContext())
                b.tvReasonError.show(true)
            } else {
                Toast.makeText(requireContext(), R.string.lock_demo_done, Toast.LENGTH_LONG).show()
                findNavController().popBackStack()
            }
        }
    }
}
