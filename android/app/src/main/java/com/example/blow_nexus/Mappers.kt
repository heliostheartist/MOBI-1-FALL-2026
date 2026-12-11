@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** "2026-12-10T07:00:00.000Z" -> mili giây. */
fun parseIso(s: String): Long =
    try { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.US).parse(s)?.time ?: 0L } catch (e: Exception) { 0L }

/** mili giây -> "2026-12-10T14:00:00+07:00" (giờ máy, kèm múi giờ để server không hiểu nhầm). */
fun toIso(ms: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date(ms))

/** Server chưa có "loại sự kiện" nên suy ra từ tên, dùng cho nhãn trên thẻ nổi bật. */
fun categoryOf(name: String): String {
    val n = name.lowercase(Locale("vi"))
    return when {
        n.contains("workshop") -> "WORKSHOP"
        n.contains("hội thảo") -> "HỘI THẢO"
        n.contains("họp") -> "HỌP CLB"
        n.contains("giao lưu") -> "GIAO LƯU"
        n.contains("hackathon") || n.contains("cuộc thi") -> "CUỘC THI"
        n.contains("chủ nhật xanh") || n.contains("tình nguyện") -> "TÌNH NGUYỆN"
        else -> "SỰ KIỆN"
    }
}

fun EventDto.toEvent() = Event(
    id = id,
    name = name,
    description = description.orEmpty(),
    location = location,
    startAt = parseIso(startAt),
    endAt = parseIso(endAt),
    capacity = capacity,
    registered = registeredCount,
    cancelled = status == "cancelled",
    isRegistered = myRegistered,
    registerDeadline = parseIso(registerDeadline),
    category = categoryOf(name)
)

fun RegistrationItemDto.toRegistration() = Registration(
    memberName = fullName,
    studentId = studentId,
    email = email,
    registeredAt = parseIso(registeredAt)
)
