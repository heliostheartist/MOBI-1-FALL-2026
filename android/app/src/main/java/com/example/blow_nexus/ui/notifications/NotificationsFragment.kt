package com.example.blow_nexus.ui.notifications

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
import com.example.clb.EventDetailActivity
import com.example.clb.NotificationViewModel
import com.example.clb.EXTRA_EVENT_ID
import android.content.Intent
import com.example.blow_nexus.NexusApp
import com.example.blow_nexus.R
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class NotificationsFragment : Fragment(R.layout.tv_screen_notifications) {
    private val model: NotificationsViewModel by activityViewModels()
    private val eventModel: NotificationViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val all = view.findViewById<android.widget.Button>(R.id.filter_all)
        val unread = view.findViewById<android.widget.Button>(R.id.filter_unread)
        val list = view.findViewById<LinearLayout>(R.id.notice_list)
        val eventList = view.findViewById<LinearLayout>(R.id.event_notice_list)
        fun render() {
            all.backgroundTintList = ContextCompat.getColorStateList(requireContext(), if (!model.unreadOnly) R.color.brand_primary else R.color.info_bg)
            all.setTextColor(ContextCompat.getColor(requireContext(), if (!model.unreadOnly) R.color.on_primary else R.color.brand_primary))
            unread.backgroundTintList = ContextCompat.getColorStateList(requireContext(), if (model.unreadOnly) R.color.brand_primary else R.color.info_bg)
            unread.setTextColor(ContextCompat.getColor(requireContext(), if (model.unreadOnly) R.color.on_primary else R.color.brand_primary))
            unread.text = "Chưa đọc · ${model.announcements.count { it.unread } + eventModel.state.value.unread}"
            renderCards(list, model.announcements.filter { !model.unreadOnly || it.unread })
        }
        fun renderEventCards() {
            eventList.removeAllViews()
            val items = eventModel.state.value.items.filter { !model.unreadOnly || !it.isRead }
            if (items.isEmpty()) {
                eventList.addView(TextView(requireContext()).apply {
                    text = if (model.unreadOnly) "Không còn thông báo sự kiện chưa đọc." else "Chưa có thông báo sự kiện."
                    setTextColor(ContextCompat.getColor(context, R.color.text_secondary)); textSize = 12f
                    setPadding(0, dp(8), 0, dp(16))
                })
                return
            }
            items.forEach { notice ->
                val card = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(context, if (!notice.isRead) R.drawable.notice_tint_bg else R.drawable.card_bg)
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
                    isClickable = notice.eventId != null
                    isFocusable = notice.eventId != null
                }
                card.addView(TextView(requireContext()).apply {
                    text = (if (!notice.isRead) "•  " else "") + notice.title
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary)); textSize = 13f
                    setTypeface(typeface, Typeface.BOLD)
                })
                card.addView(TextView(requireContext()).apply {
                    text = notice.body; setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    textSize = 12f; setPadding(0, dp(6), 0, 0)
                })
                card.addView(TextView(requireContext()).apply {
                    text = notice.createdAt.replace('T', ' ').take(16)
                    setTextColor(ContextCompat.getColor(context, R.color.brand_primary)); textSize = 10f
                    setPadding(0, dp(6), 0, 0)
                })
                card.setOnClickListener {
                    notice.eventId?.let { id -> startActivity(Intent(requireContext(), EventDetailActivity::class.java).putExtra(EXTRA_EVENT_ID, id)) }
                }
                eventList.addView(card)
            }
        }
        all.setOnClickListener { model.unreadOnly = false; render(); renderEventCards() }
        unread.setOnClickListener { model.unreadOnly = true; render(); renderEventCards() }
        view.findViewById<TextView>(R.id.mark_all_read).setOnClickListener {
            model.markAllRead(); eventModel.markAllRead(); render(); renderEventCards()
        }
        val isAdmin = (requireActivity().application as NexusApp).container.session.isAdmin
        val adminNoticeBtn = view.findViewById<TextView>(R.id.open_admin_notice_history)
        adminNoticeBtn.visibility = if (isAdmin) View.VISIBLE else View.GONE
        adminNoticeBtn.setOnClickListener {
            if (isAdmin) {
                findNavController().navigate(R.id.action_notificationsFragment_to_notificationHistoryFragment)
            }
        }
        render()
        renderEventCards()
        eventModel.refresh()
        viewLifecycleOwner.lifecycleScope.launch {
            eventModel.state.collect {
                unread.text = "Chưa đọc · ${model.announcements.count { it.unread } + it.unread}"
                renderEventCards()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        eventModel.refresh()
    }

    private fun renderCards(list: LinearLayout, items: List<ClubAnnouncement>) {
        list.removeAllViews()
        if (items.isEmpty()) {
            list.addView(TextView(requireContext()).apply {
                text = "Bạn đã đọc tất cả thông báo."
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(0, dp(28), 0, dp(28))
            })
            return
        }
        items.forEach { announcement ->
            val card = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(context, if (announcement.unread) R.drawable.notice_tint_bg else R.drawable.card_bg)
                setPadding(dp(16), dp(15), dp(16), dp(15))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
                isClickable = true
                isFocusable = true
            }
            card.addView(TextView(requireContext()).apply {
                text = (if (announcement.unread) "•  " else "") + announcement.title
                setTextColor(ContextCompat.getColor(context, R.color.text_primary)); textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
            })
            card.addView(TextView(requireContext()).apply {
                text = announcement.body; setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                textSize = 12f; setPadding(0, dp(7), 0, 0)
            })
            card.addView(TextView(requireContext()).apply {
                text = "${announcement.time} · ${announcement.sender}"
                setTextColor(ContextCompat.getColor(context, R.color.brand_primary)); textSize = 10f
                setPadding(0, dp(7), 0, 0)
            })
            card.setOnClickListener {
                model.markRead(announcement)
                findNavController().navigate(R.id.action_notificationsFragment_to_notificationDetailFragment)
            }
            list.addView(card)
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
