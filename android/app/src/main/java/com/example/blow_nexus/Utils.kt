@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

const val EXTRA_EVENT_ID = "event_id"

/** Figma màn quản lý của BĐH không có bộ lọc. Đặt false nếu muốn giống hệt (BĐH sẽ không lọc được theo trạng thái). */
const val SHOW_FILTER_FOR_ADMIN = true

/** Sửa lỗi nút bị cắt / tiêu đề đè thanh trạng thái khi app chạy tràn viền (Android 15+). */
fun View.applySystemBarsPadding() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
    }
}

/** Huy hiệu trạng thái: chữ đậm màu, nền cùng tông nhạt, bo 8dp. */
fun TextView.applyBadge(b: Badge) {
    text = b.label
    setTextColor(b.textColor)
    background = GradientDrawable().apply {
        cornerRadius = 8f * resources.displayMetrics.density
        setColor(b.bgColor)
    }
}
