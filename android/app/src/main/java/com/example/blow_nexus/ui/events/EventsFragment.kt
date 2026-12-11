@file:Suppress("SetTextI18n")

package com.example.blow_nexus.ui.events

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.databinding.ActivityEventListBinding
import com.example.clb.*
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Sự kiện nằm trong NavHost nên dùng chung thanh điều hướng của NexusActivity. */
class EventsFragment : ViewBindingFragment<ActivityEventListBinding>(ActivityEventListBinding::inflate) {

    private val vm: EventListViewModel by viewModels()
    private val notifVm: NotificationViewModel by viewModels()
    private lateinit var adapter: EventAdapter
    private var lastAdmin: Boolean? = null
    private var notifReady = false

    private fun tv(id: Int) = binding.root.findViewById<TextView>(id)
    private fun show(id: Int, visible: Boolean) {
        binding.root.findViewById<View>(id).visibility = if (visible) View.VISIBLE else View.GONE
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = EventAdapter { (id) -> openDetail(id) }
        view.findViewById<RecyclerView>(R.id.rvEvents).adapter = adapter
        view.findViewById<ChipGroup>(R.id.chipGroupFilter).setOnCheckedStateChangeListener { _, ids ->
            vm.setFilter(when (ids.firstOrNull()) {
                R.id.chipOngoing -> EventStatus.ONGOING
                R.id.chipEnded -> EventStatus.ENDED
                else -> EventStatus.UPCOMING
            })
        }
        tv(R.id.etSearch).doAfterTextChanged { vm.setQuery(it?.toString().orEmpty().trim()) }
        view.findViewById<View>(R.id.btnRetry).setOnClickListener { vm.load() }
        view.findViewById<View>(R.id.btnBell).setOnClickListener { showNotifications() }
        view.findViewById<View>(R.id.btnCreate).setOnClickListener {
            if (Session.isAdmin) startActivity(Intent(requireContext(), EventFormActivity::class.java))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { vm.state.collect { render(it) } }
                launch { notifVm.state.collect { renderBadge(it) } }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.load()
        notifVm.refresh()
    }

    private fun openDetail(id: Int) =
        startActivity(Intent(requireContext(), EventDetailActivity::class.java).putExtra(EXTRA_EVENT_ID, id))

    private fun render(s: EventListState) {
        val admin = s.isAdmin
        if (lastAdmin != null && lastAdmin != admin) {
            Toast.makeText(requireContext(), if (admin) "Vai trò: Ban điều hành" else "Vai trò: Thành viên", Toast.LENGTH_SHORT).show()
            notifVm.refresh()
        }
        lastAdmin = admin
        if (!notifReady && Session.isLoggedIn) { notifReady = true; notifVm.refresh() }

        tv(R.id.tvTitle).text = if (admin) "Quản lý sự kiện" else "Sự kiện"
        tv(R.id.tvSubtitle).text = if (admin) "Ban chủ nhiệm · ${monthTitleOf(System.currentTimeMillis())}" else "Khám phá và cùng tham gia"
        show(R.id.btnBack, false)
        show(R.id.bellWrap, !admin)
        show(R.id.btnCreate, admin)
        show(R.id.chipScroll, !admin || SHOW_FILTER_FOR_ADMIN)

        val chips = binding.root.findViewById<ChipGroup>(R.id.chipGroupFilter)
        val chipId = when (s.filter) {
            EventStatus.ONGOING -> R.id.chipOngoing
            EventStatus.ENDED, EventStatus.CANCELLED -> R.id.chipEnded
            else -> R.id.chipUpcoming
        }
        if (chips.checkedChipId != chipId) chips.check(chipId)

        adapter.submit(s.events)
        val noData = s.events.isEmpty()
        show(R.id.progress, s.loading && noData)
        show(R.id.layoutError, s.error != null && noData)
        tv(R.id.tvError).text = s.error.orEmpty()
        show(R.id.tvEmpty, !s.loading && s.error == null && noData)
    }

    private fun renderBadge(n: NotificationState) {
        val badge = tv(R.id.tvBellBadge)
        badge.text = if (n.unread > 9) "9+" else n.unread.toString()
        badge.visibility = if (n.unread > 0) View.VISIBLE else View.GONE
    }

    private fun showNotifications() {
        val items = notifVm.state.value.items
        val builder = MaterialAlertDialogBuilder(requireContext()).setTitle("Thông báo")
        if (items.isEmpty()) {
            builder.setMessage("Chưa có thông báo nào.").setPositiveButton("Đóng", null).show()
            return
        }
        val lines = Array<CharSequence>(items.size) { i ->
            val item = items[i]
            (if (item.isRead) "" else "● ") + item.title + "\n" + item.body
        }
        builder.setItems(lines) { _, which -> items[which].eventId?.let { openDetail(it) } }
            .setPositiveButton("Đánh dấu đã đọc") { _, _ -> notifVm.markAllRead() }
            .setNegativeButton("Đóng", null).show()
    }
}
