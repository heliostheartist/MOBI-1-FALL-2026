package com.example.blow_nexus.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.blow_nexus.core.di.appViewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.blow_nexus.NexusActivity
import com.example.blow_nexus.R
import com.example.blow_nexus.core.logic.ProfileFormatters
import com.example.blow_nexus.core.ui.*
import com.example.blow_nexus.databinding.TvFragmentProfileBinding
import com.example.blow_nexus.ui.session.SessionViewModel
import com.example.clb.NotificationViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : ViewBindingFragment<TvFragmentProfileBinding>(TvFragmentProfileBinding::inflate) {

    private val vm: ProfileViewModel by appViewModels { ProfileViewModel(it.session, it.profileRepository) }
    private val sessionVm: SessionViewModel by appViewModels { SessionViewModel(it.authRepository) }
    private val adapter = HistoryAdapter()

    // Chọn ảnh bằng trình chọn của hệ thống: không cần xin quyền đọc bộ nhớ
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) handlePicked(uri)
    }

    private fun handlePicked(uri: Uri) {
        val resolver = requireContext().applicationContext.contentResolver
        viewLifecycleOwner.lifecycleScope.launch {
            val jpeg = withContext(Dispatchers.IO) { AvatarProcessor.toJpeg(resolver, uri) }
            if (jpeg == null) {
                Toast.makeText(requireContext(), R.string.avatar_read_error, Toast.LENGTH_LONG).show()
            } else {
                vm.uploadAvatar(jpeg)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        b.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        b.rvHistory.adapter = adapter
        b.rvHistory.isNestedScrollingEnabled = false

        b.swipeRefresh.setOnRefreshListener { vm.refresh() }
        b.btnBell.setOnClickListener { findNavController().navigate(R.id.notificationsFragment) }
        b.ivAvatar.setOnClickListener { pickImage.launch("image/*") }
        b.tvChangeAvatar.setOnClickListener { pickImage.launch("image/*") }
        b.tvSeeAll.setOnClickListener { vm.toggleExpanded() }
        b.btnLeaveClub.setOnClickListener { findNavController().navigate(R.id.leaveClubRequestFragment) }
        b.tvEditProfile.setOnClickListener {
            val phone = vm.state.value.user?.phone
            EditProfileDialog.newInstance(phone).show(childFragmentManager, EditProfileDialog.TAG)
        }
        b.tvChangePassword.setOnClickListener {
            ChangePasswordDialog().show(childFragmentManager, ChangePasswordDialog.TAG)
        }
        b.tvLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout) { _, _ -> sessionVm.logout() }
                .show()
        }

        viewLaunch { vm.state.collect { render(it) } }
        viewLaunch {
            NotificationViewModel.unreadBadgeCount.collect { count ->
                b.tvBellBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
                b.tvBellBadge.text = if (count > 99) "99+" else count.toString()
            }
        }
        viewLaunch {
            vm.avatarDone.collect {
                Toast.makeText(requireContext(), R.string.avatar_success, Toast.LENGTH_SHORT).show()
            }
        }
        viewLaunch {
            vm.errors.collect {
                Toast.makeText(requireContext(), it.toMessage(requireContext()), Toast.LENGTH_SHORT).show()
            }
        }
        viewLaunch {
            sessionVm.loggedOut.collect { out ->
                if (out) NexusActivity.restartToAuth(requireActivity() as NexusActivity)
            }
        }
    }

    private fun render(s: ProfileUi) {
        val b = binding
        b.swipeRefresh.isRefreshing = s.refreshing
        b.tvChangeAvatar.isEnabled = !s.uploadingAvatar
        b.ivAvatar.isEnabled = !s.uploadingAvatar
        b.tvChangeAvatar.setText(if (s.uploadingAvatar) R.string.avatar_uploading else R.string.avatar_change)

        val u = s.user
        if (u != null) {
            b.tvName.text = u.fullName
            val deptNames = u.departments.orEmpty().map { it.name }
            b.tvMeta.text = ProfileFormatters.metaLine(u.studentId, deptNames)
            b.tvStatus.text = getString(statusLabelRes(u.status))
            b.tvEmail.text = u.email
            if (u.avatarUrl.isNullOrBlank()) {
                b.ivAvatar.setImageResource(R.drawable.ic_avatar_placeholder)
            } else {
                b.ivAvatar.load(u.avatarUrl) {
                    placeholder(R.drawable.ic_avatar_placeholder)
                    error(R.drawable.ic_avatar_placeholder)
                }
            }
            b.tvPhone.text = ProfileFormatters.formatPhone(u.phone) ?: getString(R.string.profile_phone_empty)
        }

        val h = s.history
        val stats = h.stats
        b.tvStatAttended.text = stats?.let { ProfileFormatters.padCount(it.attended) } ?: "--"
        b.tvStatRate.text = ProfileFormatters.percent(stats?.attendanceRatePercent)
        b.tvStatUpcoming.text = stats?.let { ProfileFormatters.padCount(it.upcoming) } ?: "--"

        adapter.submitList(h.rows)
        b.rvHistory.show(h.rows.isNotEmpty())
        b.tvHistoryEmpty.show(h.loaded && h.rows.isEmpty())
        b.tvHistoryEmpty.setText(if (h.failed) R.string.history_unavailable else R.string.history_empty)
        b.tvSeeAll.show(h.totalCount > ProfileViewModel.PREVIEW)
        b.tvSeeAll.setText(if (h.expanded) R.string.history_collapse else R.string.history_see_all)

    }
}
