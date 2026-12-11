@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

/**
 * Thông tin đăng nhập hiện tại. Module đăng nhập thật (L3, L4) chỉ cần gọi Session.set(...) sau khi đăng nhập;
 * trong lúc chưa có, app tự xin token thử qua POST /api/dev/login (xem EventListViewModel).
 */
object Session {
    var token: String? = null
        private set
    var userId: Int = 0
        private set
    var role: String = "MEMBER"      // "BDH" hoặc "MEMBER"
        private set

    val isLoggedIn: Boolean get() = token != null
    val isAdmin: Boolean get() = role == "BDH"

    fun set(token: String, userId: Int, role: String) {
        this.token = token; this.userId = userId; this.role = role
    }

    fun clear() { token = null; userId = 0; role = "MEMBER" }
}
