@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import java.util.Calendar

/** Dữ liệu giả dùng chung cho mọi màn hình (V1). Mốc thời gian tính từ hôm nay nên luôn có đủ 3 trạng thái. */
object FakeData {
    var isAdmin = true           // true = Ban điều hành, false = Thành viên
    private var nextId = 100
    private const val HOUR = 3_600_000L
    private const val MIN = 60_000L

    /** Trả về (giờ bắt đầu, giờ kết thúc) của ngày hôm nay + [days], lúc [h]:[m], kéo dài [durMin] phút. */
    private fun at(days: Int, h: Int, m: Int, durMin: Int): Pair<Long, Long> {
        val c = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, days)
            set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis to c.timeInMillis + durMin * MIN
    }

    private fun upcoming(id: Int, name: String, cat: String, desc: String, place: String, days: Int,
                         h: Int, durMin: Int, cap: Int, reg: Int, deadlineHoursBefore: Long = 14,
                         mine: Boolean = false, cancelled: Boolean = false): Event {
        val (s, e) = at(days, h, 0, durMin)
        return Event(id, name, desc, place, s, e, cap, reg, cancelled, mine,
            registerDeadline = s - deadlineHoursBefore * HOUR, category = cat)
    }

    val events = mutableListOf(
        upcoming(1, "Workshop kỹ năng làm việc nhóm", "WORKSHOP",
            "Thực hành giao tiếp, phân chia công việc và giải quyết vấn đề qua thử thách nhóm.",
            "Phòng A.301 · Khu A", 2, 8, 180, 60, 42),
        upcoming(2, "Họp CLB tháng 12", "HỌP CLB",
            "Tổng kết hoạt động và kế hoạch tháng tới.",
            "Phòng B.204", 4, 18, 120, 128, 85, deadlineHoursBefore = 2, mine = true),
        upcoming(3, "Ngày chủ nhật xanh", "TÌNH NGUYỆN",
            "Dọn dẹp khuôn viên và trồng cây cùng các thành viên CLB.",
            "Sân trường", 9, 7, 240, 50, 26),
        upcoming(4, "Giao lưu cuối năm", "GIAO LƯU",
            "Đã đủ người để thử trường hợp hết chỗ (API trả 409).",
            "Sân trường", 20, 18, 180, 100, 100),
        // Đang diễn ra: bắt đầu 1 giờ trước, kết thúc sau 2 giờ
        Event(5, "Hội thảo AI trong Android", "Tìm hiểu cách tích hợp AI vào ứng dụng Android.",
            "Hội trường A", System.currentTimeMillis() - HOUR, System.currentTimeMillis() + 2 * HOUR,
            50, 18, registerDeadline = System.currentTimeMillis() - 24 * HOUR, category = "HỘI THẢO"),
        upcoming(6, "Buổi chia sẻ Git & GitHub", "WORKSHOP",
            "Làm việc nhóm với Git.", "Phòng B1-101", -3, 14, 120, 25, 20),
        upcoming(7, "Hackathon mini", "CUỘC THI",
            "Sự kiện đã bị hủy (để demo trạng thái hủy).", "Hội trường B", 6, 8, 540, 60, 12,
            cancelled = true)
    )

    fun find(id: Int) = events.firstOrNull { it.id == id }

    fun add(e: Event) { events.add(e.copy(id = nextId++)) }

    private val people = listOf("Nguyễn Văn A", "Trần Thị B", "Lê Minh C", "Phạm Quốc D",
        "Hoàng Thu E", "Đỗ Gia F", "Vũ Hải G", "Bùi Lan H")

    fun registrationsOf(e: Event): List<Registration> =
        (0 until e.registered).map { i ->
            val name = if (i == 0 && e.isRegistered) "Bạn (tài khoản hiện tại)"
            else people[i % people.size] + if (i >= people.size) " ${i / people.size + 1}" else ""
            Registration(name, "2211%04d".format(i + 1), "sv${i + 1}@student.edu.vn",
                System.currentTimeMillis() - (i + 1) * 5 * HOUR)
        }
}
