package com.example.blow_nexus.core.ui

import android.content.Context
import com.example.blow_nexus.R
import com.example.blow_nexus.core.logic.ValidationError
import com.example.blow_nexus.core.network.ApiError

/** Đổi lỗi nhập liệu / lỗi API sang chuỗi tiếng Việt hiển thị cho người dùng. */
fun ValidationError.toMessage(c: Context): String = c.getString(
    when (this) {
        ValidationError.EMAIL_EMPTY -> R.string.v_email_empty
        ValidationError.EMAIL_INVALID -> R.string.v_email_invalid
        ValidationError.PASSWORD_EMPTY -> R.string.v_password_empty
        ValidationError.PASSWORD_TOO_SHORT -> R.string.v_password_short
        ValidationError.PASSWORD_TOO_LONG -> R.string.v_password_long
        ValidationError.PASSWORD_SAME_AS_OLD -> R.string.v_password_same
        ValidationError.OLD_PASSWORD_EMPTY -> R.string.v_old_password_empty
        ValidationError.CONFIRM_MISMATCH -> R.string.v_confirm_mismatch
        ValidationError.CODE_INVALID -> R.string.v_code_invalid
        ValidationError.PHONE_INVALID -> R.string.v_phone_invalid
        ValidationError.REASON_EMPTY -> R.string.v_reason_empty
    }
)

/** Ưu tiên thông báo tiếng Việt của server (message); lỗi mạng/timeout dùng chuỗi cục bộ. */
fun ApiError.toMessage(c: Context): String = when (code) {
    ApiError.NETWORK -> c.getString(R.string.error_network)
    ApiError.TIMEOUT -> c.getString(R.string.error_timeout)
    ApiError.NOT_ADMIN -> c.getString(R.string.error_not_admin)
    else -> message?.takeIf { it.isNotBlank() } ?: c.getString(R.string.error_generic)
}

fun roleLabelRes(role: String): Int = when (role) {
    "owner" -> R.string.role_owner
    "exec" -> R.string.role_exec
    else -> R.string.role_member
}

fun statusLabelRes(status: String): Int = when (status) {
    "active" -> R.string.status_active
    "pending" -> R.string.status_pending
    else -> R.string.status_inactive
}
