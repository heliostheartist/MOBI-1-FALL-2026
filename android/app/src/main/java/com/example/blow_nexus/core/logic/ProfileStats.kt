package com.example.blow_nexus.core.logic

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

enum class HistoryStatus { PRESENT, ABSENT, UPCOMING }

/** Một sự kiện trong lịch sử tham gia (từ GET /me/history). */
data class HistoryEntry(
    val eventId: Int,
    val title: String,
    val startTime: Instant,
    val attended: Boolean,
)

/**
 * Số liệu trên màn Cá nhân.
 * @property attendanceRatePercent null khi chưa có sự kiện nào đã diễn ra (hiển thị "--").
 */
data class ProfileStats(
    val attended: Int,
    val attendanceRatePercent: Int?,
    val upcoming: Int,
)

object ProfileStatsCalculator {

    fun statusOf(entry: HistoryEntry, now: Instant): HistoryStatus = when {
        entry.attended -> HistoryStatus.PRESENT
        entry.startTime.isAfter(now) -> HistoryStatus.UPCOMING
        else -> HistoryStatus.ABSENT
    }

    /**
     * - Đã tham gia: số sự kiện đã điểm danh.
     * - Chuyên cần: đã điểm danh / (sự kiện đã diễn ra hoặc đã điểm danh), làm tròn %.
     * - Sắp diễn ra: đã đăng ký, chưa bắt đầu, chưa điểm danh.
     */
    fun compute(entries: List<HistoryEntry>, now: Instant): ProfileStats {
        val attended = entries.count { it.attended }
        val counted = entries.count { it.attended || !it.startTime.isAfter(now) }
        val rate = if (counted == 0) null else Math.round(attended * 100.0 / counted).toInt()
        val upcoming = entries.count { !it.attended && it.startTime.isAfter(now) }
        return ProfileStats(attended, rate, upcoming)
    }

    /** "07/11" theo múi giờ của máy. */
    fun dateLabel(start: Instant, zone: ZoneId): String =
        DateTimeFormatter.ofPattern("dd/MM").withZone(zone).format(start)

    /** Server trả ISO 8601 (ví dụ 2026-12-05T13:00:00.000Z). Sai định dạng thì trả null. */
    fun parseInstantOrNull(text: String?): Instant? = try {
        if (text.isNullOrBlank()) null else Instant.parse(text)
    } catch (e: DateTimeParseException) {
        null
    }
}
