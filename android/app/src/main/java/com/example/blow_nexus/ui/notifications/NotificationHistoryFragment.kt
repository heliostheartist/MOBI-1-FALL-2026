package com.example.blow_nexus.ui.notifications

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R

class NotificationHistoryFragment : Fragment(R.layout.qt_screen_notification_history) {
    private val model: NotificationsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val list = view.findViewById<LinearLayout>(R.id.history_list)
        val search = view.findViewById<EditText>(R.id.history_search)
        view.findViewById<Button>(R.id.history_compose).setOnClickListener {
            findNavController().navigate(R.id.action_notificationHistoryFragment_to_notificationComposeFragment)
        }
        fun render() {
            view.findViewById<TextView>(R.id.history_heading).text = getString(R.string.notification_history_heading, model.announcements.size)
            list.removeAllViews()
            val query = search.text.toString().trim()
            val matches = model.announcements.filter { it.title.contains(query, true) || it.body.contains(query, true) }
            if (matches.isEmpty()) {
                list.addView(TextView(requireContext()).apply {
                    text = getString(R.string.notification_empty); textSize = 12f
                    setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                    gravity = Gravity.CENTER; setPadding(0, dp(28), 0, dp(28))
                })
            }
            matches.forEach { item ->
                val card = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(requireContext(), R.drawable.notice_tint_bg)
                    setPadding(dp(16), dp(15), dp(16), dp(15))
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
                    isClickable = true; isFocusable = true
                }
                card.addView(TextView(requireContext()).apply { text = item.title; textSize = 14f; setTypeface(typeface, Typeface.BOLD); setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary)) })
                card.addView(TextView(requireContext()).apply { text = item.body; textSize = 12f; setPadding(0, dp(7), 0, 0); setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary)) })
                card.addView(TextView(requireContext()).apply { text = getString(R.string.member_meta_format, item.time, item.sender); textSize = 10f; setPadding(0, dp(7), 0, 0); setTextColor(ContextCompat.getColor(requireContext(), R.color.brand_primary)) })
                card.setOnClickListener {
                    model.selected = item
                    findNavController().navigate(R.id.action_notificationHistoryFragment_to_notificationDetailFragment)
                }
                list.addView(card)
            }
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
