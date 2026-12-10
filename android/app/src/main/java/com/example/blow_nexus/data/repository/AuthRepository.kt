package com.example.blow_nexus.data.repository

import com.example.blow_nexus.core.network.ApiCaller
import com.example.blow_nexus.core.network.ApiError
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.api.AuthApi
import com.example.blow_nexus.core.network.dto.*
import com.example.blow_nexus.core.session.SessionManager
import kotlinx.coroutines.withTimeoutOrNull

class AuthRepository(
    private val api: AuthApi,
    private val caller: ApiCaller,
    private val session: SessionManager,
) {
    /** @param requireAdmin true ở màn đăng nhập Ban chủ nhiệm: chỉ owner/exec được vào. */
    suspend fun login(email: String, password: String, requireAdmin: Boolean): ApiResult<UserDto> {
        val res = caller.call { api.login(LoginRequest(email.trim(), password)) }
        return when (res) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val data = res.value.data
                val role = data.user.role
                if (requireAdmin && role != "owner" && role != "exec") {
                    ApiResult.Failure(ApiError(ApiError.NOT_ADMIN, null))
                } else {
                    session.save(data.token, data.user)
                    ApiResult.Success(data.user)
                }
            }
        }
    }

    suspend fun forgotPassword(email: String): ApiResult<Unit> =
        caller.call { api.forgotPassword(ForgotPasswordRequest(email.trim())) }.map { }

    suspend fun resetPassword(email: String, code: String, newPassword: String): ApiResult<Unit> =
        caller.call { api.resetPassword(ResetPasswordRequest(email.trim(), code.trim(), newPassword)) }.map { }

    /** Đổi thành công thì server cấp token mới và vô hiệu token cũ: phải thay ngay. */
    suspend fun changePassword(old: String, new: String): ApiResult<Unit> {
        val res = caller.call { api.changePassword(ChangePasswordRequest(old, new)) }
        return when (res) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                res.value.data.token?.let { session.updateToken(it) }
                ApiResult.Success(Unit)
            }
        }
    }

    /** Báo server nếu được, nhưng luôn xóa phiên trên máy, kể cả khi mất mạng. */
    suspend fun logout() {
        withTimeoutOrNull(3_000) { caller.call { api.logout() } }
        session.clear()
    }
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(value))
    is ApiResult.Failure -> this
}
