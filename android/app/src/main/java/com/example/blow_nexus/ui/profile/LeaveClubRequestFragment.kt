package com.example.blow_nexus.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.core.ui.toMessage
import com.example.blow_nexus.databinding.TvScreenLeaveClubRequestBinding
import kotlinx.coroutines.launch

/** TV-11 · UI mẫu gửi yêu cầu xin rời CLB. */
class LeaveClubRequestFragment : ViewBindingFragment<TvScreenLeaveClubRequestBinding>(TvScreenLeaveClubRequestBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.leaveRequestBack.setOnClickListener { findNavController().popBackStack() }
        binding.leaveRequestCancel.setOnClickListener { findNavController().popBackStack() }
        binding.leaveRequestSubmit.isEnabled = false
        binding.leaveRequestSubmit.text = "Kiểm tra trạng thái đơn..."
        viewLifecycleOwner.lifecycleScope.launch {
            when (val result = appContainer.leaveRequestsRepository.myRequest()) {
                is ApiResult.Success -> {
                    val existing = result.value
                    if (existing?.status == "pending") {
                        findNavController().navigate(
                            R.id.leaveClubPendingFragment,
                            bundleOf(LeaveClubPendingFragment.ARG_REASON to existing.reason),
                        )
                    } else {
                        binding.leaveRequestSubmit.isEnabled = true
                        binding.leaveRequestSubmit.text = "Gửi đơn xin rời CLB"
                    }
                }
                is ApiResult.Failure -> {
                    binding.leaveRequestSubmit.isEnabled = true
                    binding.leaveRequestSubmit.text = "Gửi đơn xin rời CLB"
                    Toast.makeText(requireContext(), result.error.toMessage(requireContext()), Toast.LENGTH_LONG).show()
                }
            }
        }
        binding.leaveRequestSubmit.setOnClickListener {
            val reason = binding.leaveRequestReason.text.toString().trim()
            if (reason.isBlank()) {
                binding.leaveRequestReason.error = "Vui lòng nhập lý do"
                return@setOnClickListener
            }
            binding.leaveRequestSubmit.isEnabled = false
            binding.leaveRequestSubmit.text = "Đang gửi đơn..."
            viewLifecycleOwner.lifecycleScope.launch {
                when (val result = appContainer.leaveRequestsRepository.submit(reason)) {
                    is ApiResult.Success -> findNavController().navigate(
                        R.id.leaveClubPendingFragment,
                        bundleOf(LeaveClubPendingFragment.ARG_REASON to result.value.reason),
                    )
                    is ApiResult.Failure -> {
                        binding.leaveRequestSubmit.isEnabled = true
                        binding.leaveRequestSubmit.text = "Gửi đơn xin rời CLB"
                        Toast.makeText(requireContext(), result.error.toMessage(requireContext()), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
