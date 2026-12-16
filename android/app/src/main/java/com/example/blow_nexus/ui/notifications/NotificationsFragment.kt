package com.example.blow_nexus.ui.notifications

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.LocalPushHelper
import com.example.clb.EXTRA_EVENT_ID
import com.example.clb.EventDetailActivity
import com.example.clb.NotificationDto
import com.example.clb.NotificationViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class NotificationsFragment : Fragment(R.layout.tv_screen_notifications) {
    private val model: NotificationsViewModel by activityViewModels()
    private val eventModel: NotificationViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val all = view.findViewById<android.widget.Button>(R.id.filter_all)
        val unread = view.findViewById<android.widget.Button>(R.id.filter_unread)
        val list = view.findViewById<LinearLayout>(R.id.notice_list)
        val eventList = view.findViewById<LinearLayout>(R.id.event_notice_list)
        val bellBadge = view.findViewById<TextView>(R.id.notifications_bell_badge)

        fun renderAll() {
            val state = eventModel.state.value
            bellBadge.visibility = if (state.unread > 0) View.VISIBLE else View.GONE
            bellBadge.text = if (state.unread > 99) "99+" else state.unread.toString()
            all.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                if (!model.unreadOnly) R.color.brand_primary else R.color.info_bg,
            )
            all.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (!model.unreadOnly) R.color.on_primary else R.color.brand_primary,
                ),
            )
            unread.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                if (model.unreadOnly) R.color.brand_primary else R.color.info_bg,
            )
            unread.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (model.unreadOnly) R.color.on_primary else R.color.brand_primary,
                ),
            )
            unread.text = "Chưa đọc · ${state.unread}"

            val clubItems = state.items.filter { !it.type.startsWith("event_") && (!model.unreadOnly || !it.isRead) }
            val eventItems = state.items.filter { it.type.startsWith("event_") && (!model.unreadOnly || !it.isRead) }
            renderClubCards(list, clubItems)
            renderEventCards(eventList, eventItems)
        }

        all.setOnClickListener { model.unreadOnly = false; renderAll() }
        unread.setOnClickListener { model.unreadOnly = true; renderAll() }
        view.findViewById<TextView>(R.id.mark_all_read).setOnClickListener {
            eventModel.markAllRead()
        }
        view.findViewById<TextView>(R.id.open_admin_notice_history).visibility = View.GONE

        renderAll()
        eventModel.refresh()

        viewLifecycleOwner.lifecycleScope.launch {
            eventModel.state.collect { state ->
                renderAll()
                val userId = requireContext().appContainer.session.user.value?.id?.toString() ?: return@collect
                state.items
                    .filter { !it.isRead && (it.type == "announcement_push" || it.type.startsWith("event_")) }
                    .forEach { n ->
                        LocalPushHelper.showPushIfNew(
                            context = requireContext(),
                            userId = userId,
                            notificationId = n.id,
                            title = n.title,
                            body = n.body,
                        )
                    }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        eventModel.refresh()
    }

    private fun renderClubCards(list: LinearLayout, items: List<NotificationDto>) {
        list.removeAllViews()
        if (items.isEmpty()) {
            list.addView(TextView(requireContext()).apply {
                text = if (model.unreadOnly) "Bạn đã đọc tất cả thông báo CLB." else "Chưa có thông báo nào từ câu lạc bộ."
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(0, dp(24), 0, dp(24))
            })
            return
        }
        items.forEach { notice ->
            val timeText = formatTime(notice.createdAt)
            val sender = notice.senderName?.ifBlank { null } ?: "Ban chủ nhiệm"
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(
                    context,
                    if (!notice.isRead) R.drawable.notice_tint_bg else R.drawable.card_bg,
                )
                setPadding(dp(16), dp(15), dp(16), dp(15))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
                isClickable = true
                isFocusable = true
            }
            card.addView(TextView(requireContext()).apply {
                text = (if (!notice.isRead) "•  " else "") + notice.title
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
            })
            card.addView(TextView(requireContext()).apply {
                text = notice.body
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
                setPadding(0, dp(7), 0, 0)
            })
            card.addView(TextView(requireContext()).apply {
                text = "$timeText · $sender"
                setTextColor(ContextCompat.getColor(context, R.color.brand_primary))
                textSize = 10f
                setPadding(0, dp(7), 0, 0)
            })
            card.setOnClickListener {
                if (!notice.isRead) eventModel.markRead(notice.id)
                model.selected = ClubAnnouncement(
                    title = notice.title,
                    body = notice.body,
                    sender = sender,
                    time = timeText,
                    recipient = "Thành viên CLB",
                    pushEnabled = notice.type == "announcement_push",
                    unread = false,
                )
                findNavController().navigate(R.id.action_notificationsFragment_to_notificationDetailFragment)
            }
            list.addView(card)
        }
    }

    private fun renderEventCards(eventList: LinearLayout, items: List<NotificationDto>) {
        eventList.removeAllViews()
        if (items.isEmpty()) {
            eventList.addView(TextView(requireContext()).apply {
                text = if (model.unreadOnly) "Không còn thông báo sự kiện chưa đọc." else "Chưa có thông báo sự kiện."
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
                setPadding(0, dp(8), 0, dp(16))
            })
            return
        }
        items.forEach { notice ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(
                    context,
                    if (!notice.isRead) R.drawable.notice_tint_bg else R.drawable.card_bg,
                )
                setPadding(dp(16), dp(14), dp(16), dp(14))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
                isClickable = notice.eventId != null
                isFocusable = notice.eventId != null
            }
            card.addView(TextView(requireContext()).apply {
                text = (if (!notice.isRead) "•  " else "") + notice.title
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
            })
            card.addView(TextView(requireContext()).apply {
                text = notice.body
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
                setPadding(0, dp(6), 0, 0)
            })
            card.addView(TextView(requireContext()).apply {
                text = formatTime(notice.createdAt)
                setTextColor(ContextCompat.getColor(context, R.color.brand_primary))
                textSize = 10f
                setPadding(0, dp(6), 0, 0)
            })
            card.setOnClickListener {
                if (!notice.isRead) eventModel.markRead(notice.id)
                notice.eventId?.let { id ->
                    startActivity(Intent(requireContext(), EventDetailActivity::class.java).putExtra(EXTRA_EVENT_ID, id))
                }
            }
            eventList.addView(card)
        }
    }

    private fun formatTime(raw: String): String = try {
        val zdt = Instant.parse(raw).atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
        String.format("%02d:%02d · %02d/%02d/%04d", zdt.hour, zdt.minute, zdt.dayOfMonth, zdt.monthValue, zdt.year)
    } catch (_: Exception) {
        raw.replace('T', ' ').take(16)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
