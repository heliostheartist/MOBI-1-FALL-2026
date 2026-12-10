package com.example.blow_nexus.core.logic

object ProfileFormatters {

    /** "2403700010 · Ban Truyền thông": ghép MSSV và các ban, bỏ phần trống. */
    fun metaLine(studentId: String?, departmentNames: List<String>): String {
        val parts = listOfNotNull(
            studentId?.trim()?.takeIf { it.isNotEmpty() },
            departmentNames.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ").takeIf { it.isNotEmpty() },
        )
        return parts.joinToString(" · ")
    }

    /** "0912345678" -> "0912 345 678"; "+84912345678" -> "+84 912 345 678". Dạng lạ thì giữ nguyên. */
    fun formatPhone(phone: String?): String? {
        val p = phone?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return when {
            Regex("^0\\d{9}$").matches(p) -> "${p.substring(0, 4)} ${p.substring(4, 7)} ${p.substring(7)}"
            Regex("^\\+84\\d{9}$").matches(p) -> "+84 ${p.substring(3, 6)} ${p.substring(6, 9)} ${p.substring(9)}"
            else -> p
        }
    }

    /** 8 -> "08", 12 -> "12" (như thiết kế). */
    fun padCount(n: Int): String = if (n in 0..9) "0$n" else n.toString()

    /** 89 -> "89%", null -> "--". */
    fun percent(p: Int?): String = if (p == null) "--" else "$p%"
}
