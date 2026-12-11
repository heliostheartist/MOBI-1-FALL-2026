@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Một màn hình, hai giao diện theo vai trò (đúng Figma):
 *  - Thành viên: "Sự kiện", có chuông thông báo.
 *  - Ban điều hành: "Quản lý sự kiện", có nút quay lại và "+ Tạo sự kiện mới".
 */
@SuppressLint("SetTextI18n")
class EventListActivity : AppCompatActivity() {

    private val vm: EventListViewModel by viewModels()
    private val notifVm: NotificationViewModel by viewModels()
    private lateinit var adapter: EventAdapter
    private var lastAdmin: Boolean? = null
    private var notifReady = false        // đã tải thông báo sau khi đăng nhập xong chưa

    private fun tv(id: Int) = findViewById<TextView>(id)
    private fun show(id: Int, visible: Boolean) { findViewById<View>(id).visibility = if (visible) View.VISIBLE else View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_list)
        findViewById<View>(android.R.id.content).applySystemBarsPadding()

        adapter = EventAdapter { (id) -> openDetail(id) }
        findViewById<RecyclerView>(R.id.rvEvents).adapter = adapter

        findViewById<ChipGroup>(R.id.chipGroupFilter).setOnCheckedStateChangeListener { _, ids ->
            vm.setFilter(
                when (ids.firstOrNull()) {
                    R.id.chipOngoing -> EventStatus.ONGOING
                    R.id.chipEnded -> EventStatus.ENDED
                    else -> EventStatus.UPCOMING
                },
            )
        }
        tv(R.id.etSearch).doAfterTextChanged { vm.setQuery(it?.toString().orEmpty().trim()) }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnRetry).setOnClickListener { vm.load() }
        findViewById<View>(R.id.btnBell).setOnClickListener { showNotifications() }
        findViewById<View>(R.id.btnCreate).setOnClickListener {
            if (Session.isAdmin) startActivity(Intent(this, EventFormActivity::class.java))
        }
        // Demo: nhấn giữ tiêu đề để đổi vai trò, dùng khi quay video cả 2 luồng
        tv(R.id.tvTitle).setOnLongClickListener { vm.switchRole(); true }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { vm.state.collect { render(it) } }
                launch { notifVm.state.collect { renderBadge(it) } }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.load()                 // quay lại từ màn khác: lấy số liệu mới nhất
        notifVm.refresh()
    }

    private fun openDetail(id: Int) =
        startActivity(Intent(this, EventDetailActivity::class.java).putExtra(EXTRA_EVENT_ID, id))

    private fun render(s: EventListState) {
        val admin = s.isAdmin
        if ((lastAdmin != null) && (lastAdmin != admin)) {
            Toast.makeText(this, if (admin) "Vai trò: Ban điều hành" else "Vai trò: Thành viên", Toast.LENGTH_SHORT).show()
            notifVm.refresh()
        }
        lastAdmin = admin
        if (!notifReady && Session.isLoggedIn) { notifReady = true; notifVm.refresh() }   // lần đăng nhập đầu tiên

        tv(R.id.tvTitle).text = if (admin) "Quản lý sự kiện" else "Sự kiện"
        tv(R.id.tvSubtitle).text =
            if (admin) "Ban chủ nhiệm · ${monthTitleOf(System.currentTimeMillis())}" else "Khám phá và cùng tham gia"
        show(R.id.btnBack, admin)
        show(R.id.bellWrap, !admin)
        show(R.id.btnCreate, admin)
        show(R.id.chipScroll, !admin || SHOW_FILTER_FOR_ADMIN)
        BottomNav.bind(this, admin)

        val chips = findViewById<ChipGroup>(R.id.chipGroupFilter)
        val chipId = when (s.filter) {
            EventStatus.ONGOING -> R.id.chipOngoing
            EventStatus.ENDED, EventStatus.CANCELLED -> R.id.chipEnded
            else -> R.id.chipUpcoming
        }
        if (chips.checkedChipId != chipId) chips.check(chipId)

        adapter.submit(s.events)
        val noData = s.events.isEmpty()
        show(R.id.progress, s.loading && noData)
        show(R.id.layoutError, (s.error != null) && noData)
        tv(R.id.tvError).text = s.error.orEmpty()
        show(R.id.tvEmpty, !s.loading && s.error == null && noData)
    }

    private fun renderBadge(n: NotificationState) {
        val badge = tv(R.id.tvBellBadge)
        badge.text = if (n.unread > 9) "9+" else n.unread.toString()
        badge.visibility = if (n.unread > 0) View.VISIBLE else View.GONE
    }

    /** V5: danh sách thông báo; chạm vào một thông báo để mở sự kiện đó. */
    private fun showNotifications() {
        val items = notifVm.state.value.items
        val builder = MaterialAlertDialogBuilder(this).setTitle("Thông báo")
        if (items.isEmpty()) {
            builder.setMessage("Chưa có thông báo nào.").setPositiveButton("Đóng", null).show()
            return
        }
        val lines = Array<CharSequence>(items.size) { i ->
            val item = items[i]
            (if (item.isRead) "" else "● ") + item.title + "\n" + item.body
        }
        builder
            .setItems(lines) { _, which -> items[which].eventId?.let { openDetail(it) } }
            .setPositiveButton("Đánh dấu đã đọc") { _, _ -> notifVm.markAllRead() }
            .setNegativeButton("Đóng", null)
            .show()
    }
}
