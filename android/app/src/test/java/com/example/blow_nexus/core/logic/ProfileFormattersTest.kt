package com.example.blow_nexus.core.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileFormattersTest {

    @Test fun meta_line() {
        assertEquals("2403700010 · Ban Truyền thông", ProfileFormatters.metaLine("2403700010", listOf("Ban Truyền thông")))
        assertEquals("2403700010 · Ban A, Ban B", ProfileFormatters.metaLine("2403700010", listOf("Ban A", "Ban B")))
        assertEquals("2403700010", ProfileFormatters.metaLine("2403700010", emptyList()))
        assertEquals("Ban A", ProfileFormatters.metaLine(null, listOf("Ban A")))
        assertEquals("Ban A", ProfileFormatters.metaLine("  ", listOf(" Ban A ", "")))
        assertEquals("", ProfileFormatters.metaLine(null, emptyList()))
    }

    @Test fun phone() {
        assertEquals("0912 345 678", ProfileFormatters.formatPhone("0912345678"))
        assertEquals("+84 912 345 678", ProfileFormatters.formatPhone("+84912345678"))
        assertEquals("028123456", ProfileFormatters.formatPhone("028123456"))   // dạng lạ giữ nguyên
        assertNull(ProfileFormatters.formatPhone(null))
        assertNull(ProfileFormatters.formatPhone("  "))
    }

    @Test fun counts_and_percent() {
        assertEquals("08", ProfileFormatters.padCount(8))
        assertEquals("00", ProfileFormatters.padCount(0))
        assertEquals("12", ProfileFormatters.padCount(12))
        assertEquals("89%", ProfileFormatters.percent(89))
        assertEquals("--", ProfileFormatters.percent(null))
    }
}
