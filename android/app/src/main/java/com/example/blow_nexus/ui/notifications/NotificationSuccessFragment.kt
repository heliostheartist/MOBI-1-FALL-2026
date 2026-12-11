package com.example.blow_nexus.ui.notifications

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R

class NotificationSuccessFragment : Fragment(R.layout.qt_screen_notification_sent) {
    private val model: NotificationsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val item = model.lastSent ?: return
        view.findViewById<TextView>(R.id.sent_title).text = item.title
        view.findViewById<TextView>(R.id.sent_body).text = item.body
        view.findViewById<TextView>(R.id.sent_count).text = "Đến ${item.recipient}"
        view.findViewById<TextView>(R.id.sent_back).setOnClickListener { goHistory() }
        view.findViewById<Button>(R.id.sent_history).setOnClickListener { goHistory() }
        view.findViewById<Button>(R.id.sent_compose_again).setOnClickListener {
            findNavController().navigate(R.id.action_notificationSuccessFragment_to_notificationComposeFragment)
        }
    }

    private fun goHistory() = findNavController().navigate(R.id.action_notificationSuccessFragment_to_notificationHistoryFragment)
}
