package com.example.blow_nexus.ui.home

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer

class HomeFragment : Fragment(R.layout.tv_screen_member_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val firstName = appContainer.session.user.value?.fullName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.lastOrNull()
            .orEmpty()
        view.findViewById<TextView>(R.id.home_greeting).text =
            if (firstName.isBlank()) "Xin chào!" else "Xin chào, $firstName!"

        val nav = findNavController()
        view.findViewById<View>(R.id.home_bell).setOnClickListener {
            nav.navigate(R.id.notificationsFragment)
        }
        view.findViewById<View>(R.id.home_latest_notice).setOnClickListener {
            nav.navigate(R.id.notificationsFragment)
        }
        view.findViewById<View>(R.id.home_see_notices).setOnClickListener {
            nav.navigate(R.id.notificationsFragment)
        }
        view.findViewById<View>(R.id.home_check_in).setOnClickListener {
            nav.navigate(R.id.scanFragment)
        }
        view.findViewById<View>(R.id.home_events).setOnClickListener {
            nav.navigate(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_history).setOnClickListener {
            nav.navigate(R.id.profileFragment)
        }
        view.findViewById<View>(R.id.home_discover).setOnClickListener {
            nav.navigate(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_see_events).setOnClickListener {
            nav.navigate(R.id.eventsFragment)
        }
        view.findViewById<View>(R.id.home_upcoming_event).setOnClickListener {
            nav.navigate(R.id.eventsFragment)
        }
    }
}
