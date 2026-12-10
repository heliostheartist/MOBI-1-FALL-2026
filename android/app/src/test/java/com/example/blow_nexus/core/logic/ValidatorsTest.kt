package com.example.blow_nexus.core.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test fun email_empty_and_invalid() {
        assertEquals(ValidationError.EMAIL_EMPTY, Validators.email("   "))
        assertEquals(ValidationError.EMAIL_INVALID, Validators.email("khong-phai-email"))
        assertEquals(ValidationError.EMAIL_INVALID, Validators.email("a@b"))
        assertEquals(ValidationError.EMAIL_INVALID, Validators.email("a b@c.vn"))
        assertEquals(ValidationError.EMAIL_INVALID, Validators.email("x".repeat(150) + "@a.vn"))
    }

    @Test fun email_valid_with_spaces_around() {
        assertNull(Validators.email("  long.tran@student.edu.vn "))
        assertNull(Validators.email("chunhiem+test@blownexus.edu.vn"))
    }

    @Test fun login_password_only_needs_to_be_present() {
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.loginPassword(""))
        assertNull(Validators.loginPassword("a"))
    }

    @Test fun new_password_rules_match_server() {
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.newPassword(""))
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, Validators.newPassword("1234567"))
        assertNull(Validators.newPassword("12345678"))
        assertNull(Validators.newPassword("a".repeat(72)))
        assertEquals(ValidationError.PASSWORD_TOO_LONG, Validators.newPassword("a".repeat(73)))
    }

    @Test fun new_password_must_differ_from_old() {
        assertEquals(ValidationError.PASSWORD_SAME_AS_OLD, Validators.newPassword("MatKhau123", "MatKhau123"))
        assertNull(Validators.newPassword("MatKhau124", "MatKhau123"))
    }

    @Test fun old_and_confirm_password() {
        assertEquals(ValidationError.OLD_PASSWORD_EMPTY, Validators.oldPassword(""))
        assertNull(Validators.oldPassword("x"))
        assertEquals(ValidationError.CONFIRM_MISMATCH, Validators.confirmPassword("abc12345", "abc12346"))
        assertNull(Validators.confirmPassword("abc12345", "abc12345"))
    }

    @Test fun reset_code_is_six_digits() {
        assertNull(Validators.resetCode("123456"))
        assertNull(Validators.resetCode(" 123456 "))
        assertEquals(ValidationError.CODE_INVALID, Validators.resetCode("12345"))
        assertEquals(ValidationError.CODE_INVALID, Validators.resetCode("1234567"))
        assertEquals(ValidationError.CODE_INVALID, Validators.resetCode("12a456"))
    }

    @Test fun phone_formats() {
        assertNull(Validators.phone(""))                 // để trống = xóa số
        assertNull(Validators.phone("0912 345 678"))
        assertNull(Validators.phone("0912.345.678"))
        assertNull(Validators.phone("+84 912 345 678"))
        assertEquals(ValidationError.PHONE_INVALID, Validators.phone("123"))
        assertEquals(ValidationError.PHONE_INVALID, Validators.phone("abc"))
        assertEquals(ValidationError.PHONE_INVALID, Validators.phone("84912345678"))
    }

    @Test fun normalize_phone() {
        assertEquals("0912345678", Validators.normalizePhone("0912 345 678"))
        assertEquals("+84912345678", Validators.normalizePhone("+84 912-345-678"))
        assertNull(Validators.normalizePhone("   "))
    }

    @Test fun lock_reason_required() {
        assertEquals(ValidationError.REASON_EMPTY, Validators.lockReason("  \n "))
        assertNull(Validators.lockReason("Vi phạm nội quy"))
    }
}
