package com.example.blow_nexus.ui.notifications

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R

class NotificationComposeFragment : Fragment(R.layout.qt_screen_notification_compose) {
    private val model: NotificationsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recipients = listOf("Toàn câu lạc bộ · 128 thành viên", "Ban Truyền thông · 48 thành viên", "Ban Kỹ thuật · 36 thành viên", "Ban Sự kiện · 28 thành viên", "Ban Hậu cần · 16 thành viên")
        val spinner = view.findViewById<Spinner>(R.id.compose_recipient)
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, recipients)
        val audience = view.findViewById<TextView>(R.id.compose_audience)
        spinner.setSelection(0)
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, row: View?, position: Int, id: Long) {
                audience.text = "Sẵn sàng gửi đến ${listOf(128, 48, 36, 28, 16)[position]} thành viên"
            }
        }
        view.findViewById<TextView>(R.id.compose_back).setOnClickListener { findNavController().navigateUp() }
        view.findViewById<Button>(R.id.compose_send).setOnClickListener {
            val title = view.findViewById<EditText>(R.id.compose_title).text.toString().trim()
            val body = view.findViewById<EditText>(R.id.compose_body).text.toString().trim()
            val titleField = view.findViewById<EditText>(R.id.compose_title)
            val bodyField = view.findViewById<EditText>(R.id.compose_body)
            if (title.isBlank()) { titleField.error = "Nhập tiêu đề"; titleField.requestFocus(); return@setOnClickListener }
            if (body.isBlank()) { bodyField.error = "Nhập nội dung thông báo"; bodyField.requestFocus(); return@setOnClickListener }
            val notice = ClubAnnouncement(
                title = title, body = body, sender = "Ban chủ nhiệm", time = "Vừa xong",
                recipient = recipients[spinner.selectedItemPosition],
                pushEnabled = view.findViewById<android.widget.CheckBox>(R.id.compose_push).isChecked,
            )
            model.add(notice)
            findNavController().navigate(R.id.action_notificationComposeFragment_to_notificationSuccessFragment)
        }
    }
}
