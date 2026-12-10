package com.example.blow_nexus.core.logic

/** Lỗi nhập liệu. Lớp giao diện đổi từng giá trị sang chuỗi tiếng Việt (xem ui/common/Messages.kt). */
enum class ValidationError {
    EMAIL_EMPTY,
    EMAIL_INVALID,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    PASSWORD_SAME_AS_OLD,
    OLD_PASSWORD_EMPTY,
    CONFIRM_MISMATCH,
    CODE_INVALID,
    PHONE_INVALID,
    REASON_EMPTY,
}

/**
 * Kiểm tra dữ liệu ngay trên máy trước khi gọi API. Các quy tắc khớp với server (zod) trong API.md:
 * mật khẩu 8–72 ký tự, mã đặt lại 6 chữ số, số điện thoại bắt đầu 0 hoặc +84 rồi 8–10 chữ số.
 * Không phụ thuộc Android nên chạy được test JUnit thuần.
 */
object Validators {
    const val MIN_PASSWORD = 8
    const val MAX_PASSWORD = 72
    const val MAX_EMAIL = 150

    private val EMAIL = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")
    private val PHONE = Regex("^(0|\\+84)\\d{8,10}$")
    private val CODE = Regex("^\\d{6}$")

    fun email(raw: String): ValidationError? {
        val v = raw.trim()
        return when {
            v.isEmpty() -> ValidationError.EMAIL_EMPTY
            v.length > MAX_EMAIL || !EMAIL.matches(v) -> ValidationError.EMAIL_INVALID
            else -> null
        }
    }

    /** Mật khẩu khi đăng nhập: chỉ cần không để trống (không kiểm độ dài để vẫn đăng nhập được tài khoản cũ). */
    fun loginPassword(raw: String): ValidationError? =
        if (raw.isEmpty()) ValidationError.PASSWORD_EMPTY else null

    fun oldPassword(raw: String): ValidationError? =
        if (raw.isEmpty()) ValidationError.OLD_PASSWORD_EMPTY else null

    fun newPassword(new: String, old: String? = null): ValidationError? = when {
        new.isEmpty() -> ValidationError.PASSWORD_EMPTY
        new.length < MIN_PASSWORD -> ValidationError.PASSWORD_TOO_SHORT
        new.length > MAX_PASSWORD -> ValidationError.PASSWORD_TOO_LONG
        old != null && new == old -> ValidationError.PASSWORD_SAME_AS_OLD
        else -> null
    }

    fun confirmPassword(new: String, confirm: String): ValidationError? =
        if (new != confirm) ValidationError.CONFIRM_MISMATCH else null

    fun resetCode(raw: String): ValidationError? =
        if (CODE.matches(raw.trim())) null else ValidationError.CODE_INVALID

    /** Bỏ khoảng trắng, dấu chấm, gạch ngang. Trống thì trả null (nghĩa là xóa số điện thoại). */
    fun normalizePhone(raw: String): String? {
        val v = raw.filter { !it.isWhitespace() && it != '.' && it != '-' }
        return v.ifEmpty { null }
    }

    /** Số điện thoại được để trống (xóa số). Có nhập thì phải đúng định dạng. */
    fun phone(raw: String): ValidationError? {
        val v = normalizePhone(raw) ?: return null
        return if (PHONE.matches(v)) null else ValidationError.PHONE_INVALID
    }

    fun lockReason(raw: String): ValidationError? =
        if (raw.isBlank()) ValidationError.REASON_EMPTY else null
}
