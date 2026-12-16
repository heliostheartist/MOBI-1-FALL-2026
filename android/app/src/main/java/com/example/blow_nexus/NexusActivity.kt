package com.example.blow_nexus

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.blow_nexus.core.session.SessionEndReason
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.LocalPushHelper
import com.example.blow_nexus.core.ui.launchWhenStarted
import com.example.blow_nexus.databinding.ActivityNexusBinding
import com.example.clb.ApiResult as ClbApiResult
import com.example.clb.EventRepository
import com.example.clb.NotificationViewModel
import com.example.clb.Session
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class NexusActivity : AppCompatActivity() {

    private val session get() = appContainer.session
    private lateinit var binding: ActivityNexusBinding

    private val topLevel = setOf(
        R.id.homeFragment, R.id.eventsFragment, R.id.scanFragment,
        R.id.notificationsFragment, R.id.profileFragment,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.bind(session)

        // Nếu đã đăng nhập với quyền Ban chủ nhiệm, vào thẳng giao diện quản trị.
        if (savedInstanceState == null && session.isLoggedIn && session.isAdmin) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityNexusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        LocalPushHelper.requestPermissionIfNeeded(this)

        val host = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val nav = host.navController

        // Chọn màn bắt đầu theo trạng thái đăng nhập (chỉ khi tạo mới, không ghi đè khi xoay màn hình).
        if (savedInstanceState == null) {
            val graph = nav.navInflater.inflate(R.navigation.nav_graph)
            graph.setStartDestination(
                if (!session.isLoggedIn) R.id.welcomeFragment else R.id.homeFragment
            )
            nav.graph = graph
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (nav.currentDestination?.id == item.itemId) return@setOnItemSelectedListener true
            if (item.itemId == R.id.homeFragment) {
                if (!nav.popBackStack(R.id.homeFragment, false)) {
                    nav.navigate(
                        R.id.homeFragment,
                        null,
                        navOptions {
                            launchSingleTop = true
                            popUpTo(R.id.nav_graph) { inclusive = true }
                        },
                    )
                }
                return@setOnItemSelectedListener true
            }
            nav.navigate(
                item.itemId,
                null,
                navOptions {
                    launchSingleTop = true
                    popUpTo(R.id.homeFragment) { inclusive = false }
                },
            )
            true
        }
        binding.bottomNav.setOnItemReselectedListener { item ->
            nav.popBackStack(item.itemId, false)
        }
        nav.addOnDestinationChangedListener { _, dest, _ ->
            binding.bottomNav.visibility =
                if (dest.id in topLevel) android.view.View.VISIBLE else android.view.View.GONE
            binding.bottomNav.menu.findItem(dest.id)?.isChecked = true
        }

        if (savedInstanceState == null) {
            when (intent.getStringExtra(EXTRA_REASON)) {
                SessionEndReason.EXPIRED.name -> toast(R.string.session_expired)
                SessionEndReason.DISABLED.name -> toast(R.string.session_disabled)
            }
        }

        launchWhenStarted {
            session.events.collect { restartToAuth(this@NexusActivity, it) }
        }

        // Polling nhẹ mỗi 5 giây khi mở app để tự bắn banner thông báo đẩy (heads-up) khi có tin mới.
        launchWhenStarted {
            while (isActive) {
                fetchAndShowUnreadPush()
                delay(5_000L)
            }
        }

        // Hiển thị badge đỏ đếm thông báo chưa đọc trên tab Thông báo ở bottom nav.
        launchWhenStarted {
            NotificationViewModel.unreadBadgeCount.collect { count ->
                if (count > 0) {
                    val badge = binding.bottomNav.getOrCreateBadge(R.id.notificationsFragment)
                    badge.isVisible = true
                    badge.number = count
                    badge.backgroundColor = android.graphics.Color.parseColor("#E5484D")
                    badge.badgeTextColor = android.graphics.Color.WHITE
                } else {
                    binding.bottomNav.removeBadge(R.id.notificationsFragment)
                }
            }
        }
    }

    private suspend fun fetchAndShowUnreadPush() {
        if (!session.isLoggedIn || session.isAdmin) return
        val userId = session.user.value?.id?.toString() ?: return
        val res = EventRepository.notifications()
        if (res is ClbApiResult.Success) {
            NotificationViewModel.unreadBadgeCount.value = res.data.unread
            res.data.items
                .filter { !it.isRead && (it.type == "announcement_push" || it.type.startsWith("event_")) }
                .forEach { n ->
                    LocalPushHelper.showPushIfNew(
                        context = this@NexusActivity,
                        userId = userId,
                        notificationId = n.id,
                        title = n.title,
                        body = n.body,
                    )
                }
        }
    }

    private fun toast(res: Int) = Toast.makeText(this, res, Toast.LENGTH_LONG).show()

    companion object {
        const val EXTRA_REASON = "reason"

        /** Quay về đầu luồng đăng nhập và xóa toàn bộ back stack. */
        fun restartToAuth(activity: AppCompatActivity, reason: SessionEndReason? = null) {
            val i = Intent(activity, NexusActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            reason?.let { i.putExtra(EXTRA_REASON, it.name) }
            activity.startActivity(i)
            activity.finish()
        }
    }
}
