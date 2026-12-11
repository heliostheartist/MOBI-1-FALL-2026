@file:Suppress("PackageDirectoryMismatch")

package com.example.clb   // đổi theo package của app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class EventStatus(val label: String) {
    UPCOMING("Sắp diễn ra"),
    ONGOING("Đang diễn ra"),
    ENDED("Đã kết thúc"),
    CANCELLED("Đã hủy")
}

/** Nhãn trạng thái đăng ký hiển thị trên huy hiệu (chi tiết) và dòng liên kết (danh sách). */
enum class Badge(val label: String, val textColor: Int, val bgColor: Int, val linkColor: Int) {
    OPEN("Đang mở đăng ký", 0xFF187457.toInt(), 0xFFE6F4EC.toInt(), 0xFF087F9E.toInt()),
    REGISTERED("Bạn đã đăng ký", 0xFF087F9E.toInt(), 0xFFE6F5F8.toInt(), 0xFF087F9E.toInt()),
    ONGOING("Đang diễn ra", 0xFF087F9E.toInt(), 0xFFE6F5F8.toInt(), 0xFF087F9E.toInt()),
    FULL("Đã hết chỗ", 0xFFA86400.toInt(), 0xFFFFF1D6.toInt(), 0xFFA86400.toInt()),
    CLOSED("Hết hạn đăng ký", 0xFF5E7280.toInt(), 0xFFE9EEF1.toInt(), 0xFF5E7280.toInt()),
    ENDED("Đã kết thúc", 0xFF5E7280.toInt(), 0xFFE9EEF1.toInt(), 0xFF5E7280.toInt()),
    CANCELLED("Đã hủy", 0xFFC62828.toInt(), 0xFFFDE8E8.toInt(), 0xFFC62828.toInt())
}

private val MONTH_EN = arrayOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
private val WEEKDAY_VI = arrayOf("Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")
private fun calOf(ms: Long): Calendar = Calendar.getInstance().apply { timeInMillis = ms }
private fun f(pattern: String, vararg a: Any) = String.format(Locale.US, pattern, *a)

fun monthTitleOf(ms: Long): String { val c = calOf(ms); return "Tháng ${c.get(Calendar.MONTH) + 1}, ${c.get(Calendar.YEAR)}" }

data class Event(
    val id: Int,
    var name: String,
    var description: String,
    var location: String,
    var startAt: Long,
    var endAt: Long,
    var capacity: Int,
    var registered: Int = 0,
    var cancelled: Boolean = false,
    var isRegistered: Boolean = false,    // tài khoản đang đăng nhập đã đăng ký chưa
    var registerDeadline: Long = startAt, // hạn chót đăng ký (mặc định = giờ bắt đầu)
    var category: String = "SỰ KIỆN"      // nhãn trên thẻ nổi bật (WORKSHOP, HỌP CLB...). Form chưa có ô này.
) {
    val status: EventStatus
        get() {
            val now = System.currentTimeMillis()
            return when {
                cancelled -> EventStatus.CANCELLED
                now < startAt -> EventStatus.UPCOMING
                now <= endAt -> EventStatus.ONGOING
                else -> EventStatus.ENDED
            }
        }

    val isFull get() = registered >= capacity

    /** forMember = true: nếu thành viên đã đăng ký thì hiện "Bạn đã đăng ký". BĐH không đăng ký nên truyền false. */
    fun badge(forMember: Boolean): Badge = when {
        status == EventStatus.CANCELLED -> Badge.CANCELLED
        status == EventStatus.ENDED -> Badge.ENDED
        forMember && isRegistered -> Badge.REGISTERED
        status == EventStatus.ONGOING -> Badge.ONGOING
        System.currentTimeMillis() > registerDeadline -> Badge.CLOSED
        isFull -> Badge.FULL
        else -> Badge.OPEN
    }

    // ----- định dạng hiển thị -----
    fun dayMonth(): String { val c = calOf(startAt); return f("%02d.%02d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1) }
    fun startTime(): String = SimpleDateFormat("HH:mm", Locale.US).format(Date(startAt))
    fun timeRange(): String { val t = SimpleDateFormat("HH:mm", Locale.US); return "${t.format(Date(startAt))} – ${t.format(Date(endAt))}" }
    fun fullDate(): String { val c = calOf(startAt); return "${WEEKDAY_VI[c.get(Calendar.DAY_OF_WEEK) - 1]}, " + SimpleDateFormat("dd/MM/yyyy", Locale.US).format(c.time) }
    fun heroDate(): String { val c = calOf(startAt); return f("%02d %s", c.get(Calendar.DAY_OF_MONTH), MONTH_EN[c.get(Calendar.MONTH)]) }
    fun year(): Int = calOf(startAt).get(Calendar.YEAR)
    fun deadlineText(): String = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.US).format(Date(registerDeadline))
    fun monthKey(): Int { val c = calOf(startAt); return c.get(Calendar.YEAR) * 12 + c.get(Calendar.MONTH) }
    fun monthTitle(): String = monthTitleOf(startAt)
    /** "Phòng A.301 · Khu A" -> "A.301" (thẻ nổi bật) */
    fun roomShort(): String = location.substringBefore(" · ").removePrefix("Phòng ").trim()
    /** "Phòng A.301 · Khu A" -> "Phòng A.301" (dòng phụ của thẻ thường) */
    fun placeShort(): String = location.substringBefore(" · ").trim()
}

data class Registration(
    val memberName: String,
    val studentId: String,
    val email: String,
    val registeredAt: Long
)
