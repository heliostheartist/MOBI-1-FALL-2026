package com.example.blow_nexus.core.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class ProfileStatsTest {
    private val now = Instant.parse("2026-12-05T00:00:00Z")
    private fun entry(id: Int, daysFromNow: Long, attended: Boolean) = HistoryEntry(
        id, "Sự kiện $id", now.plusSeconds(daysFromNow * 86400), attended,
    )

    @Test fun empty_history() {
        val s = ProfileStatsCalculator.compute(emptyList(), now)
        assertEquals(ProfileStats(0, null, 0), s)
    }

    @Test fun mixed_history() {
        // 8 buổi đã qua: có mặt 7, vắng 1; 1 buổi sắp tới -> 7/8 = 88%
        val past = (1..7).map { entry(it, -it.toLong(), true) } + entry(8, -8, false)
        val upcoming = entry(9, 3, false)
        val s = ProfileStatsCalculator.compute(past + upcoming, now)
        assertEquals(7, s.attended)
        assertEquals(88, s.attendanceRatePercent)   // 87.5 làm tròn lên
        assertEquals(1, s.upcoming)
    }

    @Test fun rate_ignores_future_events_not_attended() {
        val s = ProfileStatsCalculator.compute(listOf(entry(1, 5, false), entry(2, 6, false)), now)
        assertNull(s.attendanceRatePercent)
        assertEquals(2, s.upcoming)
    }

    @Test fun attended_before_start_counts_as_attended_not_upcoming() {
        // quét QR sớm hơn giờ bắt đầu
        val s = ProfileStatsCalculator.compute(listOf(entry(1, 1, true)), now)
        assertEquals(1, s.attended)
        assertEquals(100, s.attendanceRatePercent)
        assertEquals(0, s.upcoming)
    }

    @Test fun perfect_and_zero_rate() {
        assertEquals(100, ProfileStatsCalculator.compute(listOf(entry(1, -1, true)), now).attendanceRatePercent)
        assertEquals(0, ProfileStatsCalculator.compute(listOf(entry(1, -1, false)), now).attendanceRatePercent)
    }

    @Test fun status_of() {
        assertEquals(HistoryStatus.PRESENT, ProfileStatsCalculator.statusOf(entry(1, -1, true), now))
        assertEquals(HistoryStatus.ABSENT, ProfileStatsCalculator.statusOf(entry(1, -1, false), now))
        assertEquals(HistoryStatus.UPCOMING, ProfileStatsCalculator.statusOf(entry(1, 1, false), now))
        assertEquals(HistoryStatus.PRESENT, ProfileStatsCalculator.statusOf(entry(1, 1, true), now))
    }

    @Test fun date_label_uses_zone() {
        val t = Instant.parse("2026-11-07T20:00:00Z")           // 03:00 ngày 08/11 ở Việt Nam
        assertEquals("07/11", ProfileStatsCalculator.dateLabel(t, ZoneId.of("UTC")))
        assertEquals("08/11", ProfileStatsCalculator.dateLabel(t, ZoneId.of("Asia/Ho_Chi_Minh")))
    }

    @Test fun parse_instant() {
        assertEquals(Instant.parse("2026-12-05T13:00:00Z"), ProfileStatsCalculator.parseInstantOrNull("2026-12-05T13:00:00.000Z"))
        assertNull(ProfileStatsCalculator.parseInstantOrNull("khong-phai-ngay"))
        assertNull(ProfileStatsCalculator.parseInstantOrNull(null))
        assertNull(ProfileStatsCalculator.parseInstantOrNull(""))
    }
}
