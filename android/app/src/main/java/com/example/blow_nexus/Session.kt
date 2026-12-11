@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import com.example.blow_nexus.core.session.SessionManager
import com.example.blow_nexus.core.network.AuthInterceptor

/**
 * Cầu nối sang phiên đăng nhập thật của ứng dụng. Không giữ token/role riêng cho module sự kiện.
 */
object Session {
    private var boundSession: SessionManager? = null
    private val session get() = checkNotNull(boundSession) { "App session chưa được khởi tạo" }
    fun bind(session: SessionManager) { boundSession = session }
    fun authInterceptor() = AuthInterceptor(session)
    val token: String? get() = session.token.value
    val userId: Int get() = session.user.value?.id ?: 0
    val role: String get() = if (session.isAdmin) "BDH" else "MEMBER"
    val isLoggedIn: Boolean get() = session.isLoggedIn
    val isAdmin: Boolean get() = session.isAdmin
}
