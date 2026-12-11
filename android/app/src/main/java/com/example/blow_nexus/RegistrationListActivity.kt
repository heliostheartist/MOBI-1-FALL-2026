@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

/** Chỉ Ban điều hành được xem danh sách đăng ký (UC28). */
@SuppressLint("SetTextI18n")
class RegistrationListActivity : AppCompatActivity() {

    private val eventId by lazy { intent.getIntExtra(EXTRA_EVENT_ID, -1) }
    private val vm: RegistrationListViewModel by viewModels { RegistrationListViewModel.factory(eventId) }
    private val adapter = RegistrationAdapter()

    private fun tv(id: Int) = findViewById<TextView>(id)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration_list)
        findViewById<View>(android.R.id.content).applySystemBarsPadding()

        if ((!Session.isAdmin) || (eventId < 1)) {
            Toast.makeText(this, "Chỉ Ban điều hành mới xem được danh sách đăng ký", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        tv(R.id.tvTitle).text = "Danh sách đăng ký"
        findViewById<RecyclerView>(R.id.rvRegistrations).adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { vm.state.collect { render(it) } }
        }
    }

    private fun render(s: RegistrationListState) {
        findViewById<View>(R.id.progress).visibility = if (s.loading) View.VISIBLE else View.GONE
        val page = s.page
        if (page != null) {
            val left = page.capacity - page.registered
            tv(R.id.tvSubtitle).text = page.eventName
            tv(R.id.tvSummary).text = "${page.registered}/${page.capacity} người đăng ký"
            tv(R.id.tvSlotsLeft).text = if (left <= 0) "Đã hết chỗ" else "Còn $left chỗ trống"
            findViewById<LinearProgressIndicator>(R.id.progressCapacity).apply {
                max = page.capacity; progress = page.registered
            }
            adapter.submit(page.items)
            findViewById<View>(R.id.tvEmpty).visibility =
                if (page.items.isEmpty() && !s.loading) View.VISIBLE else View.GONE
        }
        if ((s.error != null) && (page == null)) {
            tv(R.id.tvEmpty).text = s.error
            findViewById<View>(R.id.tvEmpty).visibility = View.VISIBLE
        }
    }
}
