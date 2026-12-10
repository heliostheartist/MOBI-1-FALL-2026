package com.example.blow_nexus.ui.admin

import android.content.Intent
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.MainActivity
import com.example.blow_nexus.R
import com.example.blow_nexus.ui.common.PlaceholderFragment

/**
 * Cổng vào Ban chủ nhiệm sau khi đăng nhập (QT-19).
 * - Nút 1 mở giao diện quản trị thật của nhóm (`MainActivity`: Ban, Thành viên, Chuyển quyền...).
 * - Nút 2, 3 mở QT-18 và QT-21 do Long dựng.
 */
class AdminHomeFragment : PlaceholderFragment() {
    override val titleRes = R.string.admin_home_title
    override val primaryRes = R.string.open_admin_app
    override val secondaryRes = R.string.open_owner_account
    override val tertiaryRes = R.string.open_lock_demo

    override fun onPrimary() { startActivity(Intent(requireContext(), MainActivity::class.java)) }
    override fun onSecondary() { findNavController().navigate(R.id.ownerAccountFragment) }
    override fun onTertiary() { findNavController().navigate(R.id.lockAccountFragment) }
}
