package com.example.blow_nexus.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.databinding.PtFragmentOwnerAccountBinding

/** QT-18: Tài khoản Chủ nhiệm. Chỉ owner được vào; mở QT-21 và QT-23. */
class OwnerAccountFragment :
    ViewBindingFragment<PtFragmentOwnerAccountBinding>(PtFragmentOwnerAccountBinding::inflate) {

    private val session get() = appContainer.session

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (session.user.value?.role != "owner") {
            Toast.makeText(requireContext(), R.string.owner_forbidden, Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
            return
        }
        val b = binding
        b.toolbar.tvTitle.setText(R.string.owner_title)
        b.toolbar.tvSubtitle.setText(R.string.owner_subtitle)
        b.toolbar.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.cardLockLeave.setOnClickListener { findNavController().navigate(R.id.lockAccountFragment) }
        b.cardTransfer.setOnClickListener { findNavController().navigate(R.id.transferOwnershipFragment) }
        b.btnBackOverview.setOnClickListener { findNavController().popBackStack() }
    }
}
