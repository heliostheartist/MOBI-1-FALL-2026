@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import com.google.gson.annotations.SerializedName

// ---------- Dùng cho đăng nhập thử (chỉ khi server bật DEV_LOGIN) ----------
data class DevLoginRequest(@SerializedName("user_id") val userId: Int)
data class UserDto(val id: Int, @SerializedName("full_name") val fullName: String, val role: String)
data class DevLoginResponse(val token: String, val user: UserDto)

// ---------- Sự kiện ----------
data class EventDto(
    val id: Int,
    val name: String,
    val description: String?,
    val location: String,
    @SerializedName("start_at") val startAt: String,
    @SerializedName("end_at") val endAt: String,
    @SerializedName("register_deadline") val registerDeadline: String,
    val capacity: Int,
    @SerializedName("registered_count") val registeredCount: Int,
    @SerializedName("available_slots") val availableSlots: Int,
    @SerializedName("is_full") val isFull: Boolean,
    val status: String,                                   // upcoming | ongoing | ended | cancelled
    @SerializedName("is_registration_open") val isRegistrationOpen: Boolean,
    @SerializedName("my_registered") val myRegistered: Boolean,
    @SerializedName("my_registration_status") val myRegistrationStatus: String?,
    @SerializedName("cancelled_at") val cancelledAt: String?,
    @SerializedName("cancel_reason") val cancelReason: String?
)

data class EventRequest(
    val name: String,
    val description: String,
    val location: String,
    @SerializedName("start_at") val startAt: String,
    @SerializedName("end_at") val endAt: String,
    @SerializedName("register_deadline") val registerDeadline: String?,   // null = không gửi
    val capacity: Int
)

data class CancelRequest(val reason: String?)

data class EventListResponse(val items: List<EventDto>, val page: Int, val limit: Int, val total: Int)
data class EventResponse(val event: EventDto)
data class ActionResponse(val event: EventDto, @SerializedName("notified_count") val notifiedCount: Int)

// ---------- Đăng ký ----------
data class RegistrationDto(
    @SerializedName("event_id") val eventId: Int,
    @SerializedName("member_id") val memberId: Int,
    val status: String,
    @SerializedName("registered_at") val registeredAt: String?,
    @SerializedName("cancelled_at") val cancelledAt: String?
)
data class RegisterResponse(val registration: RegistrationDto, val event: EventDto)

data class RegistrationItemDto(
    @SerializedName("member_id") val memberId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("student_id") val studentId: String,
    val email: String,
    val status: String,
    @SerializedName("registered_at") val registeredAt: String,
    @SerializedName("cancelled_at") val cancelledAt: String?
)
data class EventSummaryDto(
    val id: Int,
    val name: String,
    val capacity: Int,
    @SerializedName("registered_count") val registeredCount: Int,
    @SerializedName("available_slots") val availableSlots: Int,
    @SerializedName("is_full") val isFull: Boolean
)
data class RegistrationListResponse(
    val event: EventSummaryDto,
    val items: List<RegistrationItemDto>,
    val page: Int, val limit: Int, val total: Int
)

// ---------- Thông báo (V5) ----------
data class NotificationDto(
    val id: Int,
    val type: String,
    @SerializedName("event_id") val eventId: Int?,
    val title: String,
    val body: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("read_at") val readAt: String?,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("sender_name") val senderName: String? = null
)
data class NotificationListResponse(
    val items: List<NotificationDto>,
    @SerializedName("unread_count") val unreadCount: Int,
    val page: Int, val limit: Int, val total: Int
)
data class OkResponse(val ok: Boolean)
