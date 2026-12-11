package com.example.blow_nexus.ui.notifications

import androidx.lifecycle.ViewModel

 data class ClubAnnouncement(
    val title: String,
    val body: String,
    val sender: String,
    val time: String,
    val recipient: String,
    val pushEnabled: Boolean = true,
    var unread: Boolean = true,
)

class NotificationsViewModel : ViewModel() {
    val announcements = mutableListOf(
        ClubAnnouncement("Đăng ký ban tổ chức workshop", "Cùng chuẩn bị cho workshop ngày 21/11. Đăng ký trước 18/11 nhé!", "Ban chủ nhiệm", "2 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubAnnouncement("Cập nhật địa điểm họp CLB", "Buổi họp ngày 25/11 sẽ diễn ra tại phòng B.204. Các bạn nhớ theo dõi lịch nhé!", "Ban sự kiện", "4 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubAnnouncement("Lịch họp CLB tháng 11", "Hẹn bạn lúc 18:00 ngày 25/11 tại phòng B.204.", "Ban sự kiện", "Hôm nay", "Toàn câu lạc bộ · 128 thành viên"),
        ClubAnnouncement("Chào mừng thành viên mới", "Cảm ơn bạn đã trở thành một phần của Blow Nexus.", "Ban chủ nhiệm", "12/11/2026", "Toàn câu lạc bộ · 128 thành viên", unread = false),
    )
    var selected: ClubAnnouncement? = null
    var lastSent: ClubAnnouncement? = null
    var unreadOnly = false

    fun add(announcement: ClubAnnouncement) {
        announcements.add(0, announcement)
        lastSent = announcement
    }

    fun markRead(announcement: ClubAnnouncement) {
        announcements.indexOfFirst { it.title == announcement.title && it.time == announcement.time }
            .takeIf { it >= 0 }?.let { announcements[it].unread = false }
        selected = announcement.copy(unread = false)
    }

    fun markAllRead() = announcements.forEach { it.unread = false }
}
