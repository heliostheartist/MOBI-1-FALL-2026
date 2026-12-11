package com.example.blow_nexus.ui.profile

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.databinding.TvScreenLeaveClubPendingBinding

/** TV-12 · Trạng thái đơn đang chờ duyệt. */
class LeaveClubPendingFragment : ViewBindingFragment<TvScreenLeaveClubPendingBinding>(TvScreenLeaveClubPendingBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.leaveStatusReason.text = arguments?.getString(ARG_REASON).orEmpty().ifBlank {
            "Lịch học thay đổi nên tôi không thể sắp xếp thời gian tham gia các hoạt động của CLB. Tôi xin rời CLB và sẽ hoàn tất bàn giao các công việc đang phụ trách."
        }
        binding.leaveStatusBack.setOnClickListener { findNavController().popBackStack() }
        binding.leaveStatusProfile.setOnClickListener { findNavController().popBackStack(R.id.profileFragment, false) }
    }

    companion object { const val ARG_REASON = "reason" }
}
