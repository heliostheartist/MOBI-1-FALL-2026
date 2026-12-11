@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.blow_nexus.R
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Dùng chung cho Tạo (không có EXTRA_EVENT_ID, UC21) và Sửa (có EXTRA_EVENT_ID, UC22). Chỉ Ban điều hành.
 * Kiểm tra nhanh ở máy trước; nếu server vẫn báo lỗi từng ô thì hiện đúng dưới ô đó.
 */
@SuppressLint("SetTextI18n")
class EventFormActivity : AppCompatActivity() {

    private val editId: Int? by lazy { intent.getIntExtra(EXTRA_EVENT_ID, -1).takeIf { it > 0 } }
    private val vm: EventFormViewModel by viewModels { EventFormViewModel.factory(editId) }

    private val day = Calendar.getInstance()
    private var dateSet = false
    private var startMin = -1
    private var endMin = -1
    private var deadlineAt = -1L
    private var prefilled = false
    private var registeredCount = 0
    private var lastFieldErrors: Map<String, String>? = null
    private val vi = Locale.forLanguageTag("vi")

    private fun tv(id: Int) = findViewById<TextView>(id)
    private fun text(id: Int) = tv(id).text?.toString().orEmpty().trim()
    private fun hhmm(m: Int) = "%02d:%02d".format(Locale.US, m / 60, m % 60)

    private val errIds: List<Int> by lazy {
        listOf(
            R.id.errName,
            R.id.errLocation,
            R.id.errDate,
            R.id.errTime,
            R.id.errCapacity,
            R.id.errDeadline,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_form)
        findViewById<View>(android.R.id.content).applySystemBarsPadding()
        if (!Session.isAdmin) {   // chỉ Ban điều hành được tạo / sửa
            Toast.makeText(this, "Chỉ Ban điều hành mới có quyền này", Toast.LENGTH_SHORT).show()
            finish(); return
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        val isEdit = editId != null
        tv(R.id.tvTitle).text = if (isEdit) "Sửa sự kiện" else "Tạo sự kiện"
        tv(R.id.tvSubtitle).text = if (isEdit) "Ban sự kiện · Chỉnh sửa" else "Ban sự kiện · Sự kiện mới"

        tv(R.id.etDate).setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                day.set(y, m, d); dateSet = true; showDate()
            }, day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Khung giờ: chọn giờ bắt đầu rồi giờ kết thúc
        tv(R.id.etTime).setOnClickListener {
            pickTime("Giờ bắt đầu", if (startMin >= 0) startMin else 8 * 60) { s ->
                pickTime("Giờ kết thúc", if (endMin >= 0) endMin else minOf(s + 120, 24 * 60 - 1)) { e ->
                    startMin = s; endMin = e; showTime()
                }
            }
        }

        // Hạn đăng ký: chọn ngày rồi giờ
        tv(R.id.etDeadline).setOnClickListener {
            val c = Calendar.getInstance().apply { if (deadlineAt > 0) timeInMillis = deadlineAt }
            DatePickerDialog(this, { _, y, m, d ->
                TimePickerDialog(this, { _, h, min ->
                    c.set(y, m, d, h, min, 0)
                    c.set(Calendar.MILLISECOND, 0)
                    deadlineAt = c.timeInMillis; showDeadline()
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { save() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { vm.state.collect { render(it) } }
                launch { vm.messages.collect { Toast.makeText(this@EventFormActivity, it, Toast.LENGTH_SHORT).show() } }
                launch {
                    vm.saved.collect {
                        Toast.makeText(this@EventFormActivity, it, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
        }
    }

    private fun render(s: EventFormState) {
        s.existing?.let { if (!prefilled) { prefilled = true; registeredCount = it.registered; prefill(it) } }

        val waiting = editId != null && s.existing == null      // đang tải sự kiện cần sửa
        findViewById<MaterialButton>(R.id.btnSave).apply {
            isEnabled = !s.saving && !waiting
            text = when {
                s.saving -> "Đang lưu..."
                editId != null -> "Lưu thay đổi"
                else -> "Tạo sự kiện"
            }
        }
        if (s.fieldErrors !== lastFieldErrors) {        // lỗi từng ô do server trả về
            lastFieldErrors = s.fieldErrors
            if (s.fieldErrors.isNotEmpty()) showServerErrors(s.fieldErrors)
        }
    }

    private fun showServerErrors(fields: Map<String, String>) {
        errIds.forEach { tv(it).visibility = View.GONE }
        fields.forEach { (key, msg) ->
            val id = when (key) {
                "name" -> R.id.errName
                "location" -> R.id.errLocation
                "start_at" -> R.id.errDate
                "end_at" -> R.id.errTime
                "capacity" -> R.id.errCapacity
                "register_deadline" -> R.id.errDeadline
                else -> null
            }
            if (id != null) {
                tv(id).apply { text = msg; visibility = View.VISIBLE }
            } else {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pickTime(title: String, initial: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(this, { _, h, m -> onPicked((h * 60) + m) }, initial / 60, initial % 60, true)
            .apply { setTitle(title) }.show()
    }

    private fun showDate() { tv(R.id.etDate).text = SimpleDateFormat("dd/MM/yyyy", vi).format(day.time) }
    private fun showTime() { if (startMin >= 0 && endMin >= 0) tv(R.id.etTime).text = "${hhmm(startMin)} – ${hhmm(endMin)}" }
    private fun showDeadline() {
        if (deadlineAt > 0) tv(R.id.etDeadline).text = SimpleDateFormat("dd/MM · HH:mm", vi).format(Date(deadlineAt))
    }

    private fun prefill(e: Event) {
        tv(R.id.etName).text = e.name
        tv(R.id.etDescription).text = e.description
        tv(R.id.etLocation).text = e.location
        tv(R.id.etCapacity).text = e.capacity.toString()
        day.timeInMillis = e.startAt; dateSet = true; showDate()
        val s = Calendar.getInstance().apply { timeInMillis = e.startAt }
        val en = Calendar.getInstance().apply { timeInMillis = e.endAt }
        startMin = s.get(Calendar.HOUR_OF_DAY) * 60 + s.get(Calendar.MINUTE)
        endMin = en.get(Calendar.HOUR_OF_DAY) * 60 + en.get(Calendar.MINUTE)
        showTime()
        if (e.registerDeadline != e.startAt) { deadlineAt = e.registerDeadline; showDeadline() }
    }

    private fun millisAt(minutes: Int): Long =
        (day.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, minutes / 60); set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun save() {
        errIds.forEach { tv(it).visibility = View.GONE }
        var ok = true
        fun fail(errId: Int, msg: String) { tv(errId).apply { text = msg; visibility = View.VISIBLE }; ok = false }

        if (text(R.id.etName).isEmpty()) fail(R.id.errName, "Nhập tên sự kiện")
        if (text(R.id.etLocation).isEmpty()) fail(R.id.errLocation, "Nhập địa điểm")
        if (!dateSet) fail(R.id.errDate, "Chọn ngày")
        if (startMin < 0 || endMin < 0) fail(R.id.errTime, "Chọn khung giờ")
        val capacity = text(R.id.etCapacity).toIntOrNull() ?: 0
        if (capacity <= 0) fail(R.id.errCapacity, "Phải lớn hơn 0")
        if (!ok) return

        if (endMin <= startMin) { fail(R.id.errTime, "Giờ kết thúc phải sau giờ bắt đầu"); return }
        val start = millisAt(startMin)
        val end = millisAt(endMin)
        if (editId == null && start < System.currentTimeMillis()) { fail(R.id.errDate, "Phải ở tương lai"); return }
        if (deadlineAt > 0 && deadlineAt > start) { fail(R.id.errDeadline, "Phải trước giờ bắt đầu"); return }
        if (editId != null && capacity < registeredCount) {
            fail(R.id.errCapacity, "Không nhỏ hơn số đã đăng ký ($registeredCount)"); return
        }

        vm.save(EventRequest(
            name = text(R.id.etName),
            description = text(R.id.etDescription),
            location = text(R.id.etLocation),
            startAt = toIso(start),
            endAt = toIso(end),
            registerDeadline = if (deadlineAt > 0) toIso(deadlineAt) else null,
            capacity = capacity
        ))
    }
}
