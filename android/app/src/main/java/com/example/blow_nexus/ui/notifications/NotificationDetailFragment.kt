package com.example.blow_nexus.ui.notifications

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R

class NotificationDetailFragment : Fragment(R.layout.qt_screen_notification_detail) {
    private val model: NotificationsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val item = model.selected ?: model.announcements.firstOrNull() ?: return
        view.findViewById<TextView>(R.id.detail_title).text = item.title
        view.findViewById<TextView>(R.id.detail_body).text = item.body
        view.findViewById<TextView>(R.id.detail_meta).text = "${item.time} · ${item.sender}"
        view.findViewById<TextView>(R.id.detail_audience).text =
            "Đã gửi đến ${item.recipient}. ${if (item.pushEnabled) "Đã bật thông báo đẩy." else "Chỉ lưu trên bảng tin nội bộ."}"
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { findNavController().navigateUp() }
        view.findViewById<Button>(R.id.detail_history).setOnClickListener { findNavController().navigateUp() }
    }
}
