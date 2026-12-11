package com.example.blow_nexus.core.network.dto

import com.google.gson.annotations.SerializedName

data class DataEnvelope<T>(val data: T)
data class Pagination(val page: Int, val limit: Int, val total: Int)
data class PagedEnvelope<T>(val data: List<T>, val pagination: Pagination?)

data class DepartmentDto(
    val id: Int,
    val name: String,
    val position: String?,
)

data class UserDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("student_id") val studentId: String?,
    val phone: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    val role: String,
    val status: String,
    val departments: List<DepartmentDto>?,
)

data class LoginRequest(val email: String, val password: String)
data class LoginData(
    val token: String,
    @SerializedName("expires_in") val expiresIn: Long?,
    val user: UserDto,
)

data class MessageData(val message: String?)
data class ForgotPasswordRequest(val email: String)
data class ResetPasswordRequest(
    val email: String,
    val code: String,
    @SerializedName("new_password") val newPassword: String,
)

data class ChangePasswordRequest(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String,
)

data class ChangePasswordData(val message: String?, val token: String?)

/** Gson bật serializeNulls nên phone = null được gửi đi để xóa số. */
data class UpdateMeRequest(val phone: String?)
data class AvatarData(@SerializedName("avatar_url") val avatarUrl: String?)

data class HistoryItemDto(
    @SerializedName("event_id") val eventId: Int,
    val title: String,
    @SerializedName("start_time") val startTime: String?,
    val registered: Boolean?,
    val attended: Boolean?,
    @SerializedName("checked_in_at") val checkedInAt: String?,
)

data class AttendanceCheckInRequest(val token: String)
data class AttendanceCheckInResult(
    @SerializedName("event_id") val eventId: Int,
    @SerializedName("event_title") val eventTitle: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("student_id") val studentId: String?,
    @SerializedName("checked_in_at") val checkedInAt: String,
)
