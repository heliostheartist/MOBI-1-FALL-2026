@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.blow_nexus.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * Phân quyền (theo bảng use case, server cũng kiểm tra lại):
 *  - Thành viên: chỉ Đăng ký / Hủy đăng ký.
 *  - Ban điều hành: chỉ Sửa sự kiện / Xem danh sách đăng ký / Hủy sự kiện.
 */
@SuppressLint("SetTextI18n")
class EventDetailActivity : AppCompatActivity() {

    private val eventId by lazy { intent.getIntExtra(EXTRA_EVENT_ID, -1) }
    private val vm: EventDetailViewModel by viewModels { EventDetailViewModel.factory(eventId) }
    private var errorDialog: AlertDialog? = null

    private fun tv(id: Int) = findViewById<TextView>(id)
    private fun btn(id: Int) = findViewById<MaterialButton>(id)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_detail)
        findViewById<View>(android.R.id.content).applySystemBarsPadding()
        if (eventId < 1) { finish(); return }

        tv(R.id.tvTitle).text = "Chi tiết sự kiện"
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // --- Thành viên: đăng ký không hỏi lại để đủ trong 2 chạm; hủy đăng ký thì xác nhận ---
        btn(R.id.btnRegister).setOnClickListener { vm.register() }
        btn(R.id.btnUnregister).setOnClickListener {
            val name = vm.state.value.event?.name.orEmpty()
            MaterialAlertDialogBuilder(this)
                .setTitle("Hủy đăng ký?")
                .setMessage("Bạn sẽ không còn trong danh sách tham gia \"$name\".")
                .setPositiveButton("Hủy đăng ký") { _, _ -> vm.unregister() }
                .setNegativeButton("Quay lại", null).show()
        }

        // --- Ban điều hành ---
        btn(R.id.btnViewRegistrations).setOnClickListener {
            if (requireAdmin()) {
                startActivity(
                    Intent(this, RegistrationListActivity::class.java).putExtra(EXTRA_EVENT_ID, eventId),
                )
            }
        }
        btn(R.id.btnEdit).setOnClickListener {
            if (requireAdmin()) {
                startActivity(
                    Intent(this, EventFormActivity::class.java).putExtra(EXTRA_EVENT_ID, eventId),
                )
            }
        }
        btn(R.id.btnCancelEvent).setOnClickListener { if (requireAdmin()) askCancel() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { vm.state.collect { render(it) } }
                launch { vm.messages.collect { Toast.makeText(this@EventDetailActivity, it, Toast.LENGTH_SHORT).show() } }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (vm.state.value.event != null) vm.refresh()    // quay lại từ màn Sửa
    }

    private fun requireAdmin(): Boolean {
        if (!Session.isAdmin) Toast.makeText(this, "Chỉ Ban điều hành mới có quyền này", Toast.LENGTH_SHORT).show()
        return Session.isAdmin
    }

    private fun askCancel() {
        val curr = vm.state.value.event ?: return
        val reason = EditText(this).apply {
            hint = "Lý do hủy (không bắt buộc)"
            isSingleLine = false
            setPadding(48, 32, 48, 16)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Hủy sự kiện?")
            .setMessage("${curr.registered} người đã đăng ký sẽ nhận thông báo hủy. Không thể hoàn tác.")
            .setView(reason)
            .setPositiveButton("Hủy sự kiện") { _, _ -> vm.cancelEvent(reason.text.toString()) }
            .setNegativeButton("Quay lại", null).show()
    }

    private fun render(s: EventDetailState) {
        findViewById<View>(R.id.progress).visibility = if (s.loading || s.busy) View.VISIBLE else View.GONE

        val event = s.event
        if (event != null) { bind(event, s.busy); return }

        // Chưa có dữ liệu mà tải lỗi: cho thử lại hoặc đóng
        if ((s.error != null) && (errorDialog?.isShowing != true)) {
            errorDialog = MaterialAlertDialogBuilder(this)
                .setTitle("Không tải được sự kiện")
                .setMessage(s.error)
                .setCancelable(false)
                .setPositiveButton("Thử lại") { _, _ -> vm.load() }
                .setNegativeButton("Đóng") { _, _ -> finish() }
                .show()
        }
    }

    private fun bind(event: Event, busy: Boolean) {
        val st = event.status
        val admin = Session.isAdmin
        val left = event.capacity - event.registered

        tv(R.id.tvSubtitle).text =
            if (admin) "Chế độ quản lý · Ban chủ nhiệm" else getString(R.string.club_full_name)

        // Poster
        tv(R.id.tvHeroTop).text = "${getString(R.string.club_name).uppercase()} / ${event.category} ${event.year()}"
        tv(R.id.tvHeroBottom).text = "${event.heroDate()} · ${event.name.uppercase()}"

        // Huy hiệu: thành viên rộng vừa chữ, BĐH trải hết chiều ngang (như Figma)
        tv(R.id.tvBadge).apply {
            applyBadge(event.badge(forMember = !admin))
            layoutParams = layoutParams.apply {
                width = if (admin) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
            }
        }

        tv(R.id.tvName).text = event.name
        tv(R.id.tvDateTime).text = "${event.timeRange()} · ${event.fullDate()}"
        tv(R.id.tvLocation).text = event.location
        tv(R.id.tvDescription).text = event.description.ifBlank { "Chưa có mô tả." }
        tv(R.id.tvStripMain).text =
            if (admin) "${event.registered} đăng ký · ${event.capacity} chỗ · $left chỗ trống"
            else "${event.registered}/${event.capacity} đã đăng ký · Còn $left chỗ"
        tv(R.id.tvDeadline).text = "Hạn đăng ký: ${event.deadlineText()}"

        findViewById<View>(R.id.layoutMember).visibility = if (admin) View.GONE else View.VISIBLE
        findViewById<View>(R.id.layoutAdmin).visibility = if (admin) View.VISIBLE else View.GONE

        if (admin) {
            val manageable = (st == EventStatus.UPCOMING) || (st == EventStatus.ONGOING)
            btn(R.id.btnEdit).isEnabled = manageable && !busy
            btn(R.id.btnCancelEvent).isEnabled = manageable && !busy
        } else {
            bindMemberButtons(event, st, busy)
        }
    }

    private fun bindMemberButtons(event: Event, st: EventStatus, busy: Boolean) {
        val register = btn(R.id.btnRegister)
        val unregister = btn(R.id.btnUnregister)
        // Hủy đăng ký chỉ khi đã đăng ký và sự kiện chưa bắt đầu (UC27)
        val canUnregister = event.isRegistered && (st == EventStatus.UPCOMING)
        unregister.visibility = if (canUnregister) View.VISIBLE else View.GONE
        unregister.isEnabled = !busy
        register.visibility = if (canUnregister) View.GONE else View.VISIBLE

        val (label, enabled) = when {
            st == EventStatus.CANCELLED -> "Sự kiện đã hủy" to false
            st == EventStatus.ENDED -> "Sự kiện đã kết thúc" to false
            event.isRegistered -> "Bạn đã đăng ký" to false          // đang diễn ra: không hủy được
            st == EventStatus.ONGOING -> "Sự kiện đang diễn ra" to false
            System.currentTimeMillis() > event.registerDeadline -> "Đã hết hạn đăng ký" to false
            event.isFull -> "Đã hết chỗ" to false
            else -> "Đăng ký tham gia" to true
        }
        register.text = label
        register.isEnabled = enabled && !busy
    }
}
