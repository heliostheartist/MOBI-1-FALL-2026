package com.example.blow_nexus

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.blow_nexus.core.session.SessionEndReason
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.launchWhenStarted
import com.example.blow_nexus.databinding.ActivityNexusBinding
import com.example.clb.Session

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

        binding.bottomNav.setupWithNavController(nav)
        nav.addOnDestinationChangedListener { _, dest, _ ->
            binding.bottomNav.visibility =
                if (dest.id in topLevel) android.view.View.VISIBLE else android.view.View.GONE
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
