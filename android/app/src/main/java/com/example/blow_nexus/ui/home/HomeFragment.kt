package com.example.blow_nexus.ui.home

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.viewLaunch
import com.example.clb.NotificationViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment(R.layout.tv_screen_member_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val firstName = appContainer.session.user.value?.fullName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.lastOrNull()
            .orEmpty()
        view.findViewById<TextView>(R.id.home_greeting).text =
            if (firstName.isBlank()) "Xin chào!" else "Xin chào, $firstName!"

        fun switchTab(@IdRes tabId: Int) {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)
            if (bottomNav != null) {
                bottomNav.selectedItemId = tabId
            } else {
                findNavController().navigate(tabId)
            }
        }

        view.findViewById<View>(R.id.home_bell).setOnClickListener {
            switchTab(R.id.notificationsFragment)
        }
        val bellBadge = view.findViewById<TextView>(R.id.home_bell_badge)
        viewLaunch {
            NotificationViewModel.unreadBadgeCount.collect { count ->
                bellBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
                bellBadge.text = if (count > 99) "99+" else count.toString()
            }
        }
        view.findViewById<View>(R.id.home_latest_notice).setOnClickListener {
            switchTab(R.id.notificationsFragment)
        }
        view.findViewById<View>(R.id.home_see_notices).setOnClickListener {
            switchTab(R.id.notificationsFragment)
        }
        view.findViewById<View>(R.id.home_check_in).setOnClickListener {
            switchTab(R.id.scanFragment)
        }
        view.findViewById<View>(R.id.home_events).setOnClickListener {
            switchTab(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_history).setOnClickListener {
            switchTab(R.id.profileFragment)
        }
        view.findViewById<View>(R.id.home_discover).setOnClickListener {
            switchTab(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_see_events).setOnClickListener {
            switchTab(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_upcoming_event).setOnClickListener {
            switchTab(R.id.eventsFragment)
        }
    }
}
