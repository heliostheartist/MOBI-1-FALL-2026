package com.example.blow_nexus

import android.os.Bundle
import android.os.CountDownTimer
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.ui.launchWhenStarted
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private data class Member(
    val id: Int,
    var name: String,
    var studentId: String,
    var email: String,
    var phone: String,
    var department: String,
    var role: String,
    var status: String = "active",
    var registered: Int = 8,
    var attended: Int = 6
)

private data class ClubTeam(
    var name: String,
    var description: String,
    val members: MutableList<String>,
    val memberCount: Int,
    val leader: String,
    val roles: MutableMap<String, String> = mutableMapOf()
)

private data class AttendanceEntry(
    val userId: Int,
    val name: String,
    val studentId: String,
    var present: Boolean,
    var checkInTime: String = ""
)

private data class MemberEvent(
    val name: String,
    val date: String,
    val timeAndPlace: String,
    val registration: String,
    val status: String
)

private data class MemberNotification(
    val title: String,
    val message: String,
    val time: String,
    var unread: Boolean = true
)

class MainActivity : AppCompatActivity() {
    private val teams = mutableListOf(
        ClubTeam("Ban Truyền thông", "Trưởng ban: Nguyễn Minh Thư", mutableListOf("Trần Huỳnh Long", "Phạm Đăng Hoàng Thiên"), 48, "Nguyễn Minh Thư"),
        ClubTeam("Ban Kỹ thuật", "Trưởng ban: Phạm Đăng Hoàng Thiên", mutableListOf("Phạm Đăng Hoàng Thiên", "Trần Thành Đạt"), 36, "Phạm Đăng Hoàng Thiên"),
        ClubTeam("Ban Hậu cần", "Trưởng ban: Lê Hoàng Nam", mutableListOf("Hồ Ngọc Vân Anh"), 16, "Lê Hoàng Nam"),
        ClubTeam("Ban Sự kiện", "Trưởng ban: Trần Nguyễn Phương Vy", mutableListOf("Trần Nguyễn Phương Vy"), 28, "Trần Nguyễn Phương Vy")
    )
    private val members = mutableListOf(
        Member(1, "Trần Huỳnh Long", "2403700010", "long@example.com", "0901234567", "Truyền thông", "Thành viên", registered = 8, attended = 6),
        Member(2, "Phạm Đăng Hoàng Thiên", "2403700151", "thien@example.com", "0912345678", "Kỹ thuật", "Trưởng ban", registered = 12, attended = 10),
        Member(3, "Hồ Ngọc Vân Anh", "2403700192", "vananh@example.com", "0987654321", "Hậu cần", "Ban điều hành", registered = 10, attended = 9),
        Member(4, "Trần Nguyễn Phương Vy", "2403700319", "vy@example.com", "0934567890", "Sự kiện", "Ban điều hành", registered = 7, attended = 7),
        Member(5, "Trần Thành Đạt", "2403700251", "dat@example.com", "0905678123", "Kỹ thuật", "Thành viên", registered = 6, attended = 4)
    )
    private val attendanceEntries = mutableListOf(
        AttendanceEntry(1, "Trần Huỳnh Long", "2403700010", true, "07:56"),
        AttendanceEntry(2, "Phạm Đăng Hoàng Thiên", "2403700151", true, "07:58"),
        AttendanceEntry(3, "Hồ Ngọc Vân Anh", "2403700192", true, "07:59"),
        AttendanceEntry(4, "Trần Nguyễn Phương Vy", "2403700319", false),
        AttendanceEntry(5, "Trần Thành Đạt", "2403700251", false)
    )
    private val memberEvents = listOf(
        MemberEvent("Workshop kỹ năng làm việc nhóm", "21.11", "08:00 – 11:00 · Phòng A.301", "42/60 đã đăng ký · Còn 18 chỗ", "Sắp diễn ra"),
        MemberEvent("Họp CLB tháng 11", "25.11", "18:00 · Phòng B.204", "85/128 đã đăng ký", "Sắp diễn ra"),
        MemberEvent("Ngày chủ nhật xanh", "29.11", "07:00 · Công viên thành phố", "26/50 đã đăng ký", "Sắp diễn ra"),
        MemberEvent("Ngày hội thành viên", "12.11", "08:00 · Hội trường", "Đang diễn ra", "Đang diễn ra"),
        MemberEvent("Tập huấn kỹ năng", "28.10", "08:00 · Phòng A.301", "Đã kết thúc", "Đã kết thúc")
    )
    private val memberNotifications = mutableListOf(
        MemberNotification("Đăng ký ban tổ chức workshop", "Cùng chuẩn bị cho workshop ngày 21/11. Đăng ký trước 18/11 nhé!", "2 giờ trước · Ban chủ nhiệm"),
        MemberNotification("Cập nhật địa điểm họp CLB", "Buổi họp ngày 25/11 sẽ diễn ra tại phòng B.204. Các bạn nhớ theo dõi lịch nhé!", "4 giờ trước · Ban sự kiện"),
        MemberNotification("Lịch họp CLB tháng 11", "Hẹn bạn lúc 18:00 ngày 25/11 tại phòng B.204.", "Hôm nay · Ban sự kiện"),
        MemberNotification("Chào mừng thành viên mới", "Cảm ơn bạn đã trở thành một phần của Blow Nexus.", "12/11/2026 · Ban chủ nhiệm", unread = false)
    )
    private lateinit var container: FrameLayout
    private lateinit var bottomNav: View
    private var selectedMember: Member? = null
    private var selectedTeam: ClubTeam? = null
    private var memberListNavId = R.id.nav_teams
    private var editing = false
    private var query = ""
    private var departmentFilter = "Tất cả ban"
    private var roleFilter = "Tất cả vai trò"
    private var statusFilter = "active"
    private var departmentChip = "Tất cả ban"
    private var roleChip = "Vai trò"
    private var statusChip = "Hoạt động"
    private var attendanceQuery = ""
    private var attendanceFilter = "present"
    private var qrGeneration = 1
    private var attendanceDataLoaded = false
    private var attendanceRegistered = 42
    private var attendancePresent = 34
    private var attendanceAbsent = 8
    private var statisticsFrom: String? = null
    private var statisticsTo: String? = null
    private var qrCountdown: CountDownTimer? = null
    private var screenBack: (() -> Unit)? = null
    private var flashEnabled = false
    private lateinit var cameraPermissionLauncher: ActivityResultLauncher<String>
    private var camera: Camera? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraExecutor: ExecutorService? = null
    private val qrScanner = BarcodeScanning.getClient()
    private var scanInProgress = false
    private var attendanceTitle = ""
    private var attendanceCheckedAt = ""
    private var attendanceMemberName = ""
    private var attendanceMemberId = ""
    private var memberEventFilter = "Sắp diễn ra"
    private var memberEventQuery = ""
    private var showUnreadNotificationsOnly = false
    private val otherPresentCount = 31
    private val otherAbsentCount = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val frame = container.findViewById<FrameLayout>(R.id.member_scan_frame)
            if (granted && frame != null) bindCamera(frame)
            else if (frame != null) showCameraPermissionMessage(frame)
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        container = findViewById(R.id.screen_container)
        bottomNav = findViewById(R.id.bottom_navigation)
        findViewById<View>(R.id.nav_teams).setOnClickListener { showTeams() }
        findViewById<View>(R.id.nav_profile).setOnClickListener { showAdminAccount() }
        findViewById<View>(R.id.nav_overview).setOnClickListener { showAttendanceStatistics() }
        findViewById<View>(R.id.nav_events).setOnClickListener { showAttendanceEventDetail() }
        findViewById<View>(R.id.nav_notifications).setOnClickListener {
            selectedTeam = null
            memberListNavId = R.id.nav_notifications
            showList()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        launchWhenStarted {
            appContainer.session.events.collect { NexusActivity.restartToAuth(this@MainActivity, it) }
        }
        showTeams()
    }

    private fun showTeams() {
        memberListNavId = R.id.nav_teams
        screenBack = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_teams)
        val view = layoutInflater.inflate(R.layout.qt_screen_teams, container, false)
        container.removeAllViews(); container.addView(view)
        val addTeam = view.findViewById<TextView>(R.id.add_team)
        addTeam.setOnClickListener { showTeamForm(null) }
        view.findViewById<TextView>(R.id.team_count).text = "128 thành viên · 4 ban chuyên môn"
        val list = view.findViewById<LinearLayout>(R.id.team_list)
        list.removeAllViews()
        teams.forEach { team ->
            val card = layoutInflater.inflate(R.layout.qt_item_team, list, false)
            card.findViewById<TextView>(R.id.team_name).text = team.name
            card.findViewById<TextView>(R.id.team_summary).text = team.description
            card.findViewById<TextView>(R.id.team_member_count).text = team.memberCount.toString()
            card.setOnClickListener { selectedTeam = team; showTeamDetail(team) }
            list.addView(card)
        }
    }

    private fun showTeamForm(team: ClubTeam?) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_form, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_form_title).text = if (team == null) "Tạo ban mới" else "Sửa thông tin ban"
        view.findViewById<TextView>(R.id.team_form_back).setOnClickListener { if (team == null) showTeams() else showTeamDetail(team) }
        view.findViewById<EditText>(R.id.team_form_name).setText(team?.name?.removePrefix("Ban ").orEmpty())
        view.findViewById<EditText>(R.id.team_form_description).setText(team?.description.orEmpty())
        view.findViewById<Button>(R.id.save_team).setOnClickListener {
            val name = view.findViewById<EditText>(R.id.team_form_name).text.toString().trim()
            val description = view.findViewById<EditText>(R.id.team_form_description).text.toString().trim()
            if (name.isBlank()) { view.findViewById<EditText>(R.id.team_form_name).error = "Nhập tên ban"; return@setOnClickListener }
            if (team == null) teams.add(ClubTeam("Ban $name", description, mutableListOf(), 0, "Chưa có Trưởng ban")) else { team.name = "Ban $name"; team.description = description }
            Toast.makeText(this, if (team == null) "Đã tạo ban" else "Đã cập nhật ban", Toast.LENGTH_SHORT).show()
            showTeams()
        }
    }

    private fun showTeamDetail(team: ClubTeam) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_detail, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_detail_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.team_detail_name).text = team.name
        view.findViewById<TextView>(R.id.team_detail_description).text = team.description.ifBlank { "Chưa có mô tả cho ban này." }
        view.findViewById<TextView>(R.id.edit_team).setOnClickListener { showTeamForm(team) }
        view.findViewById<TextView>(R.id.assign_member).setOnClickListener { showTeamMembers(team) }
        view.findViewById<Button>(R.id.open_team_member_list).setOnClickListener {
            departmentFilter = team.name.removePrefix("Ban ")
            departmentChip = departmentFilter
            selectedTeam = team
            memberListNavId = R.id.nav_teams
            showList()
        }
        val list = view.findViewById<LinearLayout>(R.id.team_detail_members)
        list.removeAllViews()
        if (team.members.isEmpty()) list.addView(TextView(this).apply { text = "Ban chưa có thành viên"; setTextColor(getColor(R.color.muted)); setPadding(4, 16, 4, 16) })
        team.members.forEach { name ->
            val row = layoutInflater.inflate(R.layout.qt_item_team_member, list, false)
            row.findViewById<TextView>(R.id.team_member_name).text = name
            row.findViewById<TextView>(R.id.team_member_role).text = teamRole(team, name)
            row.setOnClickListener { chooseTeamRole(team, name) }
            list.addView(row)
        }
    }

    private fun showTeamMembers(team: ClubTeam) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_members, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_members_back).setOnClickListener { showTeamDetail(team) }
        view.findViewById<TextView>(R.id.team_members_title).text = "Thành viên · ${team.name}"
        val list = view.findViewById<LinearLayout>(R.id.assignable_member_list)
        members.forEach { member ->
            val row = layoutInflater.inflate(R.layout.qt_item_assignable_member, list, false)
            row.findViewById<TextView>(R.id.assignable_name).text = member.name
            row.findViewById<TextView>(R.id.assignable_meta).text = "${member.studentId} · ${member.department}"
            val check = row.findViewById<CheckBox>(R.id.assignable_check)
            check.isChecked = team.members.contains(member.name)
            check.setOnCheckedChangeListener { _, checked ->
            if (checked && !team.members.contains(member.name)) { team.members.add(member.name); team.roles[member.name] = "Thành viên" }
                if (!checked) team.members.remove(member.name)
            }
            row.setOnClickListener { check.isChecked = !check.isChecked }
            list.addView(row)
        }
        view.findViewById<Button>(R.id.save_team_members).setOnClickListener { showTeamDetail(team) }
    }

    private fun teamRole(team: ClubTeam, name: String) = team.roles.getOrPut(name) { if (team.members.firstOrNull() == name) "Trưởng ban" else "Thành viên" }

    private fun chooseTeamRole(team: ClubTeam, name: String) {
        AlertDialog.Builder(this).setTitle("Vai trò · $name").setItems(arrayOf("Trưởng ban", "Phó ban", "Thành viên", "Gỡ khỏi ban")) { _, which ->
            when (which) {
                0 -> {
                    team.members.forEach { existing -> if (teamRole(team, existing) == "Trưởng ban") team.roles[existing] = "Thành viên" }
                    team.roles[name] = "Trưởng ban"
                    team.members.remove(name); team.members.add(0, name)
                }
                1 -> { team.roles[name] = "Phó ban"; team.members.remove(name); team.members.add(if (team.members.isEmpty()) 0 else 1, name) }
                2 -> { team.roles[name] = "Thành viên"; team.members.remove(name); team.members.add(name) }
                3 -> { team.members.remove(name); team.roles.remove(name) }
            }
            showTeamDetail(team)
        }.show()
    }

    private fun showList() {
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(memberListNavId)
        val view = layoutInflater.inflate(R.layout.qt_screen_members, container, false)
        container.removeAllViews()
        container.addView(view)
        view.findViewById<TextView>(R.id.member_list_back).setOnClickListener {
            selectedTeam?.let { showTeamDetail(it) } ?: showTeams()
        }
        view.findViewById<TextView>(R.id.add_member).setOnClickListener { showForm(null) }
        view.findViewById<TextView>(R.id.member_count).text = "128 thành viên"
        view.findViewById<TextView>(R.id.member_section_title).text = "Danh sách thành viên"
        view.findViewById<TextView>(R.id.filter_department).apply {
            text = "$departmentChip⌄"
            setOnClickListener { chooseFilter("Ban", listOf("Tất cả ban", "Truyền thông", "Kỹ thuật", "Hậu cần", "Sự kiện")) { value -> departmentFilter = value; departmentChip = if (value == "Tất cả ban") value else value; showList() } }
        }
        view.findViewById<TextView>(R.id.filter_role).apply {
            text = "$roleChip⌄"
            setOnClickListener { chooseFilter("Vai trò", listOf("Tất cả vai trò", "Thành viên", "Trưởng ban", "Ban điều hành")) { value -> roleFilter = value; roleChip = if (value == "Tất cả vai trò") "Vai trò" else value; showList() } }
        }
        view.findViewById<TextView>(R.id.filter_status).apply {
            text = "$statusChip⌄"
            setOnClickListener { chooseFilter("Trạng thái", listOf("active", "pending", "left", "locked")) { value -> statusFilter = value; statusChip = statusLabel(value); showList() } }
        }
        view.findViewById<EditText>(R.id.search_members).apply {
            setText(query)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { query = s?.toString().orEmpty(); renderMembers(view) }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        renderMembers(view)
    }

    private fun renderMembers(screen: View) {
        val list = screen.findViewById<LinearLayout>(R.id.member_list)
        list.removeAllViews()
        val filtered = members.filter { member ->
            (member.name.contains(query, true) || member.studentId.contains(query, true)) &&
                (departmentFilter == "Tất cả ban" || member.department == departmentFilter) &&
                (roleFilter == "Tất cả vai trò" || member.role == roleFilter) && member.status == statusFilter
        }
        screen.findViewById<TextView>(R.id.member_count).text = "${128 + (members.size - 5)} thành viên đang hoạt động"
        val total = if (query.isBlank() && departmentFilter == "Tất cả ban" && roleFilter == "Tất cả vai trò" && statusFilter == "active") 128 + (members.size - 5) else filtered.size
        screen.findViewById<TextView>(R.id.pagination).text = "Đang hiển thị ${filtered.size} / $total    ‹  Trang 1  ›"
        if (filtered.isEmpty()) {
            val empty = TextView(this).apply { text = "Không tìm thấy thành viên phù hợp"; setTextColor(getColor(R.color.muted)); textSize = 14f; setPadding(8, 22, 8, 22) }
            list.addView(empty)
            return
        }
        filtered.forEach { member ->
            val card = layoutInflater.inflate(R.layout.qt_item_member, list, false)
            card.findViewById<TextView>(R.id.item_name).text = member.name
            card.findViewById<TextView>(R.id.item_meta).text = "${member.studentId} · ${member.department}"
            card.findViewById<TextView>(R.id.item_role).text = "${member.role}   →"
            card.setOnClickListener { selectedMember = member; showDetail(member) }
            list.addView(card)
        }
    }

    private fun chooseFilter(title: String, options: List<String>, selected: (String) -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setItems(options.toTypedArray()) { _, which -> selected(options[which]) }.show()
    }

    private fun showAttendanceEventDetail() {
        qrCountdown?.cancel()
        screenBack = { showTeams() }
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_events)
        val view = layoutInflater.inflate(R.layout.qt_screen_event_detail_attendance, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.event_detail_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.open_attendance_qr).setOnClickListener { showAttendanceQr() }
        view.findViewById<TextView>(R.id.open_attendance_list).setOnClickListener { showAttendanceList() }
    }

    private fun showAttendanceQr() {
        screenBack = { showAttendanceEventDetail() }
        qrCountdown?.cancel()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_attendance_qr, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.attendance_qr_back).setOnClickListener { showAttendanceEventDetail() }
        view.findViewById<TextView>(R.id.qr_present_counter).text = "${currentPresentCount()}/42"
        view.findViewById<TextView>(R.id.qr_open_attendance_list).setOnClickListener { showAttendanceList() }
        view.findViewById<TextView>(R.id.regenerate_attendance_qr).setOnClickListener { createAttendanceQr(view) }
        createAttendanceQr(view)
    }

    private fun createAttendanceQr(screen: View) {
        qrCountdown?.cancel()
        screen.findViewById<ImageView>(R.id.attendance_qr_art).setImageDrawable(null)
        screen.findViewById<TextView>(R.id.attendance_qr_countdown).text = "Đang lấy mã từ máy chủ..."
        val action = screen.findViewById<TextView>(R.id.regenerate_attendance_qr)
        action.isEnabled = false
        screen.findViewById<TextView>(R.id.attendance_qr_generation_label).text = "Đang tạo mã QR..."
        apiRequest("POST", "/events/${BuildConfig.ATTENDANCE_EVENT_ID}/qr", JSONObject().put("valid_minutes", 0.75)) { status, body ->
            action.isEnabled = true
            if (status !in 200..299) {
                screen.findViewById<TextView>(R.id.attendance_qr_generation_label).text = apiError(body, status)
                return@apiRequest
            }
            try {
                val data = body.getJSONObject("data")
                val token = data.getString("token")
                val expiresAt = Instant.parse(data.getString("expires_at"))
                val left = (expiresAt.toEpochMilli() - System.currentTimeMillis()).coerceAtLeast(0L)
                val matrix = MultiFormatWriter().encode(token, BarcodeFormat.QR_CODE, 512, 512)
                val bitmap = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
                for (y in 0 until matrix.height) for (x in 0 until matrix.width) bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                screen.findViewById<ImageView>(R.id.attendance_qr_art).setImageBitmap(bitmap)
                screen.findViewById<TextView>(R.id.attendance_qr_generation_label).text = "QR động · Mã hiệu lực 45 giây"
                startQrCountdown(screen, left)
            } catch (_: Exception) {
                screen.findViewById<TextView>(R.id.attendance_qr_generation_label).text = "Phản hồi tạo mã QR không hợp lệ"
            }
        }
    }

    private fun startQrCountdown(screen: View, durationMillis: Long) {
        qrCountdown?.cancel()
        val label = screen.findViewById<TextView>(R.id.attendance_qr_countdown)
        qrCountdown = object : CountDownTimer(durationMillis, 1_000) {
            override fun onTick(millisUntilFinished: Long) {
                label.text = "Mã có hiệu lực trong  00:${(millisUntilFinished / 1_000).toString().padStart(2, '0')}"
            }
            override fun onFinish() { label.text = "Mã QR đã hết hạn · Tạo lại mã" }
        }.start()
    }

    private fun showAttendanceList() {
        qrCountdown?.cancel()
        screenBack = { showAttendanceEventDetail() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_attendance_list, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.attendance_list_back).setOnClickListener { showAttendanceEventDetail() }
        view.findViewById<TextView>(R.id.attendance_filter_present).setOnClickListener { attendanceFilter = "present"; renderAttendanceList(view) }
        view.findViewById<TextView>(R.id.attendance_filter_absent).setOnClickListener { attendanceFilter = "absent"; renderAttendanceList(view) }
        view.findViewById<EditText>(R.id.attendance_search).apply {
            setText(attendanceQuery)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { attendanceQuery = s?.toString().orEmpty(); renderAttendanceList(view) }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        view.findViewById<TextView>(R.id.manual_attendance_action).setOnClickListener { showManualAttendanceDialog(view) }
        renderAttendanceList(view)
        loadAttendanceList(view)
    }

    private fun currentPresentCount() = if (attendanceDataLoaded) attendancePresent else otherPresentCount + attendanceEntries.count { it.present }
    private fun currentAbsentCount() = if (attendanceDataLoaded) attendanceAbsent else otherAbsentCount + attendanceEntries.count { !it.present }

    private fun loadAttendanceList(screen: View) {
        apiRequest("GET", "/events/${BuildConfig.ATTENDANCE_EVENT_ID}/attendance") { status, body ->
            if (status !in 200..299) {
                Toast.makeText(this, apiError(body, status), Toast.LENGTH_LONG).show()
                return@apiRequest
            }
            try {
                val data = body.getJSONObject("data")
                val summary = data.getJSONObject("summary")
                attendanceRegistered = summary.optInt("registered")
                attendancePresent = summary.optInt("present")
                attendanceAbsent = summary.optInt("absent")
                attendanceEntries.clear()
                val present = data.getJSONArray("present")
                for (index in 0 until present.length()) {
                    val row = present.getJSONObject(index)
                    val userId = row.getInt("user_id")
                    attendanceEntries.add(AttendanceEntry(userId, row.optString("full_name").ifBlank { "Thành viên #$userId" }, row.optString("student_id").ifBlank { userId.toString() }, true, row.optString("checked_in_at")))
                }
                val absent = data.getJSONArray("absent")
                for (index in 0 until absent.length()) {
                    val row = absent.getJSONObject(index)
                    val userId = row.getInt("user_id")
                    attendanceEntries.add(AttendanceEntry(userId, row.optString("full_name").ifBlank { "Thành viên #$userId" }, row.optString("student_id").ifBlank { userId.toString() }, false))
                }
                attendanceDataLoaded = true
                renderAttendanceList(screen)
            } catch (_: Exception) {
                Toast.makeText(this, "Dữ liệu điểm danh từ API không hợp lệ", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderAttendanceList(screen: View) {
        val present = currentPresentCount()
        val absent = currentAbsentCount()
        val registered = if (attendanceDataLoaded) attendanceRegistered else 42
        screen.findViewById<TextView>(R.id.attendance_registered_count).text = "$registered\nĐăng ký"
        screen.findViewById<TextView>(R.id.attendance_present_count).text = "$present\nCó mặt"
        screen.findViewById<TextView>(R.id.attendance_absent_count).text = "${absent.toString().padStart(2, '0')}\nChưa có mặt"
        screen.findViewById<TextView>(R.id.attendance_filter_present).apply {
            text = "Có mặt · $present"
            setBackgroundColor(getColor(if (attendanceFilter == "present") R.color.primary else R.color.chip_bg))
            setTextColor(getColor(if (attendanceFilter == "present") R.color.white else R.color.primary))
        }
        screen.findViewById<TextView>(R.id.attendance_filter_absent).apply {
            text = "Chưa có mặt · $absent"
            setBackgroundColor(getColor(if (attendanceFilter == "absent") R.color.primary else R.color.chip_bg))
            setTextColor(getColor(if (attendanceFilter == "absent") R.color.white else R.color.primary))
        }
        val rows = screen.findViewById<LinearLayout>(R.id.attendance_rows)
        rows.removeAllViews()
        val filtered = attendanceEntries.filter {
            it.present == (attendanceFilter == "present") &&
                (it.name.contains(attendanceQuery, true) || it.studentId.contains(attendanceQuery, true))
        }
        if (filtered.isEmpty()) {
            rows.addView(TextView(this).apply {
                text = "Không có thành viên phù hợp"
                setTextColor(getColor(R.color.muted)); textSize = 13f; setPadding(dp(12), dp(16), dp(12), dp(16))
            })
        }
        filtered.forEach { entry ->
            val row = TextView(this).apply {
                text = "${entry.name}                         ${if (entry.present) entry.checkInTime else "Chưa điểm danh"}\nID: ${entry.studentId}"
                setTextColor(getColor(R.color.ink)); textSize = 13f
                setPadding(dp(14), dp(12), dp(14), dp(8))
                background = getDrawable(R.drawable.card_bg)
            }
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            row.minHeight = dp(62)
            rows.addView(row, params)
            if (!entry.present) row.setOnClickListener { confirmManualAttendance(entry, screen) }
        }
        screen.findViewById<TextView>(R.id.attendance_list_footer).text = "Hiển thị ${filtered.size} / ${if (attendanceFilter == "present") present else absent}  ·  ${if (attendanceDataLoaded) "Dữ liệu trực tiếp" else "Dữ liệu mẫu · chưa kết nối API"}"
    }

    private fun showManualAttendanceDialog(screen: View) {
        val absent = attendanceEntries.filter { !it.present }
        if (absent.isEmpty()) {
            Toast.makeText(this, "Tất cả thành viên mẫu đã điểm danh", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Điểm danh thủ công")
            .setItems(absent.map { "${it.name} · ${it.studentId}" }.toTypedArray()) { _, index ->
                confirmManualAttendance(absent[index], screen)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun confirmManualAttendance(entry: AttendanceEntry, screen: View) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận điểm danh")
            .setMessage("Đánh dấu ${entry.name} có mặt tại sự kiện?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xác nhận") { _, _ ->
                apiRequest("POST", "/events/${BuildConfig.ATTENDANCE_EVENT_ID}/attendance/manual", JSONObject().put("user_id", entry.userId)) { status, body ->
                    if (status in 200..299) {
                        attendanceFilter = "present"
                        loadAttendanceList(screen)
                        Toast.makeText(this, "Đã cập nhật điểm danh", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(this, apiError(body, status), Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun showMemberProfile() {
        screenBack = { showTeams() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_profile, container, false)
        container.removeAllViews(); container.addView(view)
        val member = members.first { it.studentId == "2403700010" }
        view.findViewById<TextView>(R.id.member_profile_name).text = member.name
        view.findViewById<TextView>(R.id.member_profile_meta).text = "${member.studentId}  ·  Ban ${member.department}"
        view.findViewById<TextView>(R.id.member_profile_email).text = member.email
        view.findViewById<TextView>(R.id.member_profile_edit).text = "${member.phone}  ·  Chỉnh sửa hồ sơ →"
        bindMemberNavigation(view, "profile")
        view.findViewById<TextView>(R.id.member_profile_edit).setOnClickListener { showMemberProfileEditor(view, member) }
        view.findViewById<TextView>(R.id.member_history_all).setOnClickListener { showMemberHistory() }
        view.findViewById<TextView>(R.id.member_profile_change_password).setOnClickListener { showChangePasswordDialog() }
        view.findViewById<TextView>(R.id.member_profile_logout).setOnClickListener { confirmMemberLogout() }
    }

    private fun bindMemberNavigation(screen: View, active: String) {
        val routes = listOf(
            Triple(R.id.member_nav_home, "home") { showMemberHome() },
            Triple(R.id.member_nav_events, "events") { showMemberEvents() },
            Triple(R.id.member_nav_scan, "scan") { showMemberScan() },
            Triple(R.id.member_nav_notifications, "notifications") { showMemberNotifications() },
            Triple(R.id.member_nav_profile, "profile") { showMemberProfile() }
        )
        routes.forEach { (id, tab, action) ->
            screen.findViewById<View>(id)?.apply {
                isClickable = true
                setOnClickListener { action() }
                setBackgroundResource(if (tab == active) R.drawable.nav_selected else android.R.color.transparent)
            }
        }
    }

    private fun showMemberHome() {
        screenBack = { showTeams() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_home, container, false)
        container.removeAllViews(); container.addView(view)
        bindMemberNavigation(view, "home")
        view.findViewById<View>(R.id.home_notifications).setOnClickListener { showMemberNotifications() }
        view.findViewById<View>(R.id.home_attendance_shortcut).setOnClickListener { showMemberScan() }
        view.findViewById<View>(R.id.home_events_shortcut).setOnClickListener { showMemberEvents() }
        view.findViewById<View>(R.id.home_history_shortcut).setOnClickListener { showMemberProfile(); showMemberHistory() }
        view.findViewById<View>(R.id.home_events_all).setOnClickListener { showMemberEvents() }
        view.findViewById<View>(R.id.home_event_card).setOnClickListener { showMemberEventDetails(memberEvents.first()) }
        view.findViewById<View>(R.id.home_news_all).setOnClickListener { showMemberNotifications() }
        view.findViewById<View>(R.id.home_news_card).setOnClickListener { showMemberNotifications() }
    }

    private fun showMemberEvents() {
        screenBack = { showMemberHome() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_events, container, false)
        container.removeAllViews(); container.addView(view)
        bindMemberNavigation(view, "events")
        view.findViewById<TextView>(R.id.member_event_filter_upcoming).setOnClickListener { memberEventFilter = "Sắp diễn ra"; renderMemberEvents(view) }
        view.findViewById<TextView>(R.id.member_event_filter_ongoing).setOnClickListener { memberEventFilter = "Đang diễn ra"; renderMemberEvents(view) }
        view.findViewById<TextView>(R.id.member_event_filter_finished).setOnClickListener { memberEventFilter = "Đã kết thúc"; renderMemberEvents(view) }
        view.findViewById<EditText>(R.id.member_event_search).apply {
            setText(memberEventQuery)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { memberEventQuery = s?.toString().orEmpty(); renderMemberEvents(view) }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        renderMemberEvents(view)
    }

    private fun renderMemberEvents(screen: View) {
        val filters = mapOf("Sắp diễn ra" to R.id.member_event_filter_upcoming, "Đang diễn ra" to R.id.member_event_filter_ongoing, "Đã kết thúc" to R.id.member_event_filter_finished)
        filters.forEach { (label, id) ->
            screen.findViewById<TextView>(id).apply {
                setBackgroundColor(getColor(if (memberEventFilter == label) R.color.primary else R.color.white))
                setTextColor(getColor(if (memberEventFilter == label) R.color.white else R.color.muted))
            }
        }
        val visibleEvents = memberEvents.filter { it.status == memberEventFilter && it.name.contains(memberEventQuery, true) }
        screen.findViewById<TextView>(R.id.member_event_month).text = "Tháng 11, 2026                                        ${visibleEvents.size} sự kiện"
        val list = screen.findViewById<LinearLayout>(R.id.member_event_list)
        list.removeAllViews()
        if (visibleEvents.isEmpty()) {
            list.addView(TextView(this).apply { text = "Không có sự kiện phù hợp"; setTextColor(getColor(R.color.muted)); textSize = 13f; setPadding(dp(8), dp(18), dp(8), dp(18)) })
        }
        visibleEvents.forEach { event ->
            val card = TextView(this).apply {
                text = "${event.date}    ${event.name}\n${event.timeAndPlace}\n${event.registration}    Xem chi tiết →"
                setTextColor(getColor(R.color.ink)); textSize = 13f; setPadding(dp(16), dp(14), dp(16), dp(14))
                background = getDrawable(R.drawable.card_bg); isClickable = true
            }
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
            list.addView(card, params)
            card.setOnClickListener { showMemberEventDetails(event) }
        }
    }

    private fun showMemberEventDetails(event: MemberEvent) {
        val message = "${event.status} · ${event.date}\n${event.timeAndPlace}\n${event.registration}"
        val builder = AlertDialog.Builder(this).setTitle(event.name).setMessage(message).setNegativeButton("Đóng", null)
        if (event.status == "Đang diễn ra") {
            builder.setPositiveButton("Điểm danh") { _, _ -> showMemberScan() }
        } else if (event.status == "Sắp diễn ra") {
            builder.setPositiveButton("Đăng ký") { _, _ -> Toast.makeText(this, "Đã ghi nhận đăng ký mẫu", Toast.LENGTH_SHORT).show() }
        }
        builder.show()
    }

    private fun showMemberNotifications() {
        screenBack = { showMemberHome() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_notifications, container, false)
        container.removeAllViews(); container.addView(view)
        bindMemberNavigation(view, "notifications")
        view.findViewById<TextView>(R.id.member_notifications_all).setOnClickListener { showUnreadNotificationsOnly = false; renderMemberNotifications(view) }
        view.findViewById<TextView>(R.id.member_notifications_unread).setOnClickListener { showUnreadNotificationsOnly = true; renderMemberNotifications(view) }
        view.findViewById<TextView>(R.id.member_notifications_mark_all).setOnClickListener {
            memberNotifications.forEach { it.unread = false }
            renderMemberNotifications(view)
            Toast.makeText(this, "Đã đánh dấu tất cả là đã đọc", Toast.LENGTH_SHORT).show()
        }
        renderMemberNotifications(view)
    }

    private fun renderMemberNotifications(screen: View) {
        val unreadCount = memberNotifications.count { it.unread }
        screen.findViewById<TextView>(R.id.member_notifications_unread).text = "Chưa đọc · $unreadCount"
        screen.findViewById<TextView>(R.id.member_notifications_all).setBackgroundColor(getColor(if (!showUnreadNotificationsOnly) R.color.primary else R.color.chip_bg))
        screen.findViewById<TextView>(R.id.member_notifications_all).setTextColor(getColor(if (!showUnreadNotificationsOnly) R.color.white else R.color.primary))
        screen.findViewById<TextView>(R.id.member_notifications_unread).setBackgroundColor(getColor(if (showUnreadNotificationsOnly) R.color.primary else R.color.chip_bg))
        screen.findViewById<TextView>(R.id.member_notifications_unread).setTextColor(getColor(if (showUnreadNotificationsOnly) R.color.white else R.color.primary))
        val list = screen.findViewById<LinearLayout>(R.id.member_notifications_list)
        list.removeAllViews()
        memberNotifications.filter { !showUnreadNotificationsOnly || it.unread }.forEach { notification ->
            val card = TextView(this).apply {
                text = "•  ${notification.title}\n${notification.message}\n${notification.time}"
                setTextColor(getColor(R.color.ink)); textSize = 13f; setPadding(dp(14), dp(14), dp(14), dp(14))
                setBackgroundColor(getColor(if (notification.unread) R.color.chip_bg else R.color.white)); isClickable = true
            }
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
            list.addView(card, params)
            card.setOnClickListener {
                notification.unread = false
                renderMemberNotifications(screen)
                AlertDialog.Builder(this).setTitle(notification.title).setMessage(notification.message).setPositiveButton("Đóng", null).show()
            }
        }
        if (list.childCount == 0) list.addView(TextView(this).apply { text = "Không còn thông báo chưa đọc"; setTextColor(getColor(R.color.muted)); setPadding(dp(8), dp(16), dp(8), dp(16)) })
    }

    private fun showMemberProfileEditor(screen: View, member: Member) {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val emailInput = EditText(this).apply { hint = "Email"; inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS; setText(member.email) }
        val phoneInput = EditText(this).apply { hint = "Số điện thoại"; inputType = android.text.InputType.TYPE_CLASS_PHONE; setText(member.phone) }
        form.addView(emailInput); form.addView(phoneInput)
        AlertDialog.Builder(this).setTitle("Chỉnh sửa hồ sơ").setView(form).setNegativeButton("Hủy", null).setPositiveButton("Lưu") { _, _ ->
            val email = emailInput.text.toString().trim()
            val phone = phoneInput.text.toString().trim()
            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() || phone.isBlank()) {
                Toast.makeText(this, "Email hoặc số điện thoại chưa hợp lệ", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            member.email = email; member.phone = phone
            screen.findViewById<TextView>(R.id.member_profile_email).text = member.email
            screen.findViewById<TextView>(R.id.member_profile_edit).text = "${member.phone}  ·  Chỉnh sửa hồ sơ →"
            Toast.makeText(this, "Đã lưu hồ sơ mẫu", Toast.LENGTH_SHORT).show()
        }.show()
    }

    private fun showChangePasswordDialog() {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val oldPassword = EditText(this).apply { hint = "Mật khẩu hiện tại"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        val newPassword = EditText(this).apply { hint = "Mật khẩu mới (ít nhất 8 ký tự)"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        form.addView(oldPassword); form.addView(newPassword)
        AlertDialog.Builder(this).setTitle("Đổi mật khẩu").setView(form).setNegativeButton("Hủy", null).setPositiveButton("Cập nhật", null).create().also { dialog ->
            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    if (oldPassword.text.isNullOrBlank()) oldPassword.error = "Nhập mật khẩu hiện tại"
                    else if (newPassword.text.length < 8) newPassword.error = "Mật khẩu mới cần ít nhất 8 ký tự"
                    else { dialog.dismiss(); Toast.makeText(this, "Đã cập nhật mật khẩu mẫu", Toast.LENGTH_SHORT).show() }
                }
            }
            dialog.show()
        }
    }

    private fun confirmMemberLogout() {
        AlertDialog.Builder(this).setTitle("Đăng xuất").setMessage("Bạn muốn kết thúc phiên thành viên trên thiết bị này?")
            .setNegativeButton("Ở lại", null).setPositiveButton("Đăng xuất") { _, _ ->
                Toast.makeText(this, "Đã đăng xuất khỏi phiên thành viên mẫu", Toast.LENGTH_SHORT).show()
                showTeams()
            }.show()
    }

    private fun showMemberScan() {
        cameraProvider?.unbindAll()
        camera = null
        scanInProgress = false
        screenBack = { showMemberProfile() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_attendance_scan, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.member_scan_back).setOnClickListener { showMemberProfile() }
        view.findViewById<TextView>(R.id.member_scan_flash).setOnClickListener {
            flashEnabled = !flashEnabled
            view.findViewById<TextView>(R.id.member_scan_flash).text = if (flashEnabled) "ϟ   Tắt đèn flash" else "ϟ   Bật đèn flash"
            camera?.cameraControl?.enableTorch(flashEnabled)
        }
        val frame = view.findViewById<FrameLayout>(R.id.member_scan_frame)
        frame.setOnClickListener {
            if (camera == null && ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) bindCamera(frame)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) bindCamera(frame)
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun showCameraPermissionMessage(frame: FrameLayout) {
        Toast.makeText(this, "Cần quyền camera để quét QR. Chạm vào khung để thử lại.", Toast.LENGTH_LONG).show()
        frame.setOnClickListener { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
    }

    private fun bindCamera(frame: FrameLayout) {
        for (index in frame.childCount - 1 downTo 0) if (frame.getChildAt(index) is PreviewView) frame.removeViewAt(index)
        val previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        frame.addView(previewView, 0, FrameLayout.LayoutParams(-1, -1))
        cameraExecutor?.shutdown()
        cameraExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(cameraExecutor!!) { imageProxy -> analyzeQr(imageProxy) }
                provider.unbindAll()
                camera = provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                camera?.cameraControl?.enableTorch(flashEnabled)
            } catch (_: Exception) {
                Toast.makeText(this, "Không thể mở camera trên thiết bị này", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun analyzeQr(imageProxy: androidx.camera.core.ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null || scanInProgress) { imageProxy.close(); return }
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        qrScanner.process(input)
            .addOnSuccessListener { barcodes ->
                val token = barcodes.firstOrNull { it.format == Barcode.FORMAT_QR_CODE }?.rawValue
                if (!token.isNullOrBlank() && !scanInProgress) {
                    scanInProgress = true
                    cameraProvider?.unbindAll()
                    submitAttendance(token)
                }
            }
            .addOnFailureListener { }
            .addOnCompleteListener { imageProxy.close() }
    }

    private fun submitAttendance(token: String) {
        apiRequest("POST", "/attendance", JSONObject().put("token", token)) { status, body ->
            if (status in 200..299) {
                val data = body.optJSONObject("data")
                attendanceTitle = data?.optString("event_title").orEmpty()
                attendanceCheckedAt = data?.optString("checked_in_at").orEmpty()
                val userId = data?.optInt("user_id") ?: 0
                attendanceMemberName = data?.optString("full_name")?.takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: if (userId > 0) "Thành viên #$userId" else "Thành viên"
                attendanceMemberId = data?.optString("student_id")?.takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: if (userId > 0) userId.toString() else "Chưa có dữ liệu"
                showMemberAttendanceSuccess()
            } else {
                Toast.makeText(this, apiError(body, status), Toast.LENGTH_LONG).show()
                scanInProgress = false
                val frame = container.findViewById<FrameLayout>(R.id.member_scan_frame)
                if (frame != null) frame.setOnClickListener { bindCamera(frame) }
            }
        }
    }

    private fun apiRequest(method: String, path: String, payload: JSONObject = JSONObject(), done: (Int, JSONObject) -> Unit) {
        Thread {
            var status = 0
            var result = JSONObject()
            try {
                val connection = (URL(BuildConfig.API_BASE_URL.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Content-Type", "application/json")
                    val token = appContainer.session.token.value
                    if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
                }
                if (method != "GET") {
                    connection.doOutput = true
                    connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                }
                status = connection.responseCode
                val stream = if (status >= 400) connection.errorStream else connection.inputStream
                if (stream != null) result = JSONObject(stream.bufferedReader().use { it.readText() })
                connection.disconnect()
            } catch (error: Exception) {
                result = JSONObject().put("message", error.message ?: "Không kết nối được máy chủ")
            }
            runOnUiThread { done(status, result) }
        }.start()
    }

    private fun apiError(body: JSONObject, status: Int): String =
        body.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
            ?: body.optString("message").takeIf { it.isNotBlank() }
            ?: if (status == 0) "Không kết nối được API. Kiểm tra địa chỉ máy chủ." else "API trả lỗi HTTP $status"

    private fun showMemberAttendanceSuccess() {
        screenBack = { showMemberScan() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_attendance_success, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.attendance_success_event).text = attendanceTitle.ifBlank { "Sự kiện" }
        view.findViewById<TextView>(R.id.attendance_success_details).text = "Thành viên: $attendanceMemberName\n\nID: $attendanceMemberId\n\nThời gian: $attendanceCheckedAt\n\nTrạng thái: Đã điểm danh"
        view.findViewById<TextView>(R.id.member_attendance_success_back).setOnClickListener { showMemberScan() }
        view.findViewById<TextView>(R.id.member_attendance_home).setOnClickListener { showMemberHome() }
        view.findViewById<TextView>(R.id.member_attendance_history).setOnClickListener { showMemberHistory() }
    }

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        cameraExecutor?.shutdown()
        qrScanner.close()
        qrCountdown?.cancel()
        super.onDestroy()
    }

    private fun showMemberHistory() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Lịch sử tham gia")
            .setMessage("Đang tải lịch sử...")
            .setPositiveButton("Đóng", null)
            .create()
        dialog.show()
        apiRequest("GET", "/me/history?page=1&limit=100") { status, body ->
            if (!dialog.isShowing) return@apiRequest
            if (status !in 200..299) {
                dialog.setMessage(apiError(body, status))
                return@apiRequest
            }
            try {
                val rows = body.getJSONArray("data")
                val history = (0 until rows.length()).map { index ->
                    val row = rows.getJSONObject(index)
                    val eventDate = row.optString("start_time").take(10)
                    val attended = row.optBoolean("attended")
                    "${row.optString("title")} · $eventDate · ${if (attended) "Đã có mặt" else "Đã đăng ký, chưa có mặt"}"
                }
                dialog.setMessage(history.ifEmpty { listOf("Chưa có lịch sử đăng ký sự kiện.") }.joinToString("\n\n"))
            } catch (_: Exception) {
                dialog.setMessage("Phản hồi lịch sử từ API không hợp lệ")
            }
        }
    }

    private fun showAttendanceStatistics() {
        qrCountdown?.cancel()
        screenBack = { showTeams() }
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_attendance_statistics, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.statistics_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.statistics_period_filter).setOnClickListener {
            val options = listOf("Tháng 11, 2026", "Tháng 10, 2026", "Tháng 9, 2026", "Toàn thời gian")
            AlertDialog.Builder(this).setTitle("Lọc thống kê").setItems(options.toTypedArray()) { _, index ->
                val range = when (index) {
                    0 -> "2026-11-01" to "2026-11-30"
                    1 -> "2026-10-01" to "2026-10-31"
                    2 -> "2026-09-01" to "2026-09-30"
                    else -> null
                }
                statisticsFrom = range?.first
                statisticsTo = range?.second
                view.findViewById<TextView>(R.id.statistics_period_filter).text = options[index]
                loadAttendanceStatistics(view)
            }.show()
        }
        loadAttendanceStatistics(view)
    }

    private fun loadAttendanceStatistics(screen: View) {
        val rangeQuery = if (statisticsFrom != null && statisticsTo != null) "from=$statisticsFrom&to=$statisticsTo&" else ""
        val eventRows = screen.findViewById<LinearLayout>(R.id.statistics_event_rows)
        val memberRows = screen.findViewById<LinearLayout>(R.id.statistics_member_list)
        eventRows.removeAllViews()
        memberRows.removeAllViews()
        screen.findViewById<TextView>(R.id.statistics_events_count).text = "…\nĐang tải"
        screen.findViewById<TextView>(R.id.statistics_present_count).text = "…\nĐang tải"
        screen.findViewById<TextView>(R.id.statistics_attendance_rate).text = "…\nĐang tải"
        apiRequest("GET", "/stats/events?${rangeQuery}page=1&limit=100") { status, body ->
            if (status !in 200..299) {
                eventRows.addView(TextView(this).apply { text = apiError(body, status); setPadding(dp(8), dp(12), dp(8), dp(12)) })
                return@apiRequest
            }
            try {
                val rows = body.getJSONArray("data")
                var registered = 0
                var attended = 0
                val chartLines = mutableListOf<String>()
                for (index in 0 until rows.length()) {
                    val row = rows.getJSONObject(index)
                    val title = row.optString("title")
                    val count = row.optInt("registered")
                    val present = row.optInt("attended")
                    registered += count
                    attended += present
                    val rate = if (count > 0) present * 100 / count else 0
                    chartLines.add("$title · $rate%")
                    eventRows.addView(TextView(this).apply {
                        text = "$title · $rate%\n$present/$count có mặt / đăng ký"
                        textSize = 13f
                        setTextColor(getColor(R.color.ink))
                        setPadding(dp(8), dp(8), dp(8), dp(8))
                    })
                }
                screen.findViewById<TextView>(R.id.statistics_events_count).text = rows.length().toString() + "\nĐã tổ chức"
                screen.findViewById<TextView>(R.id.statistics_present_count).text = "$attended\nLượt có mặt"
                val overallRate = if (registered > 0) attended * 100 / registered else 0
                screen.findViewById<TextView>(R.id.statistics_attendance_rate).text = "$overallRate%\nTỷ lệ tham gia"
                screen.findViewById<TextView>(R.id.statistics_chart).text =
                    chartLines.take(4).ifEmpty { listOf("Chưa có dữ liệu trong khoảng thời gian này") }.joinToString("\n")
            } catch (_: Exception) {
                eventRows.addView(TextView(this).apply { text = "Dữ liệu thống kê sự kiện không hợp lệ"; setPadding(dp(8), dp(12), dp(8), dp(12)) })
            }
        }
        apiRequest("GET", "/stats/members?${rangeQuery}page=1&limit=100") { status, body ->
            if (status !in 200..299) {
                memberRows.addView(TextView(this).apply { text = apiError(body, status); setPadding(dp(8), dp(12), dp(8), dp(12)) })
                return@apiRequest
            }
            try {
                val rows = body.getJSONArray("data")
                for (index in 0 until rows.length()) {
                    val row = rows.getJSONObject(index)
                    val name = row.optString("full_name")
                    val registered = row.optInt("registered")
                    val attended = row.optInt("attended")
                    val rate = row.optDouble("attendance_rate", 0.0) * 100
                    memberRows.addView(TextView(this).apply {
                        text = name + " · " + String.format("%.0f", rate) + "%\n" + attended + "/" + registered + " sự kiện có mặt"
                        textSize = 13f
                        setTextColor(getColor(R.color.ink))
                        setPadding(dp(8), dp(8), dp(8), dp(8))
                    })
                }
                if (rows.length() == 0) memberRows.addView(TextView(this).apply { text = "Chưa có dữ liệu thành viên"; setPadding(dp(8), dp(12), dp(8), dp(12)) })
            } catch (_: Exception) {
                memberRows.addView(TextView(this).apply { text = "Dữ liệu thống kê thành viên không hợp lệ"; setPadding(dp(8), dp(12), dp(8), dp(12)) })
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun updateBottomNav(activeId: Int) {
        val navItems = listOf(
            Triple(R.id.nav_overview, R.id.icon_overview, R.id.label_overview),
            Triple(R.id.nav_teams, R.id.icon_teams, R.id.label_teams),
            Triple(R.id.nav_events, R.id.icon_events, R.id.label_events),
            Triple(R.id.nav_notifications, R.id.icon_notifications, R.id.label_notifications),
            Triple(R.id.nav_profile, R.id.icon_profile, R.id.label_profile)
        )
        navItems.forEach { (id, iconId, labelId) ->
            findViewById<View>(id).setBackgroundResource(if (id == activeId) R.drawable.nav_selected else android.R.color.transparent)
            val color = getColor(if (id == activeId) R.color.primary else R.color.muted)
            findViewById<ImageView>(iconId).setColorFilter(color)
            findViewById<TextView>(labelId).setTextColor(color)
        }
    }

    private fun showAdminAccount() {
        screenBack = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_profile)
        val view = layoutInflater.inflate(R.layout.qt_screen_admin_account, container, false)
        container.removeAllViews(); container.addView(view)

        appContainer.session.user.value?.let { user ->
            val initials = user.fullName.trim().split(Regex("\\s+"))
                .takeLast(2).mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
                .joinToString("").ifBlank { "BN" }
            view.findViewById<TextView>(R.id.admin_avatar).text = initials
            view.findViewById<TextView>(R.id.admin_role_label).text =
                if (user.role == "owner") "CHỦ NHIỆM HIỆN TẠI" else "BAN ĐIỀU HÀNH"
            view.findViewById<TextView>(R.id.admin_name).text = user.fullName
            view.findViewById<TextView>(R.id.admin_email).text = user.email
        }

        view.findViewById<Button>(R.id.open_locked_account).setOnClickListener { showLockedAccount() }
        view.findViewById<Button>(R.id.open_chair_transfer).setOnClickListener { showChairTransfer() }
        view.findViewById<Button>(R.id.btn_admin_logout).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout) { _, _ ->
                    lifecycleScope.launch {
                        appContainer.authRepository.logout()
                        NexusActivity.restartToAuth(this@MainActivity)
                    }
                }
                .show()
        }
        view.findViewById<Button>(R.id.open_leave_club_approval).setOnClickListener { showLeaveClubApproval() }
    }

    private fun showLockedAccount() {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_locked_account, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.locked_account_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.locked_account_home).setOnClickListener { showAdminAccount() }
    }

    private fun showChairTransfer() {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.chair_transfer_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.chair_transfer_continue).setOnClickListener { showTransferConfirmation() }
    }

    private fun showTransferConfirmation() {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_confirmation, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.transfer_confirmation_back).setOnClickListener { showChairTransfer() }
        view.findViewById<TextView>(R.id.transfer_back_to_selection).setOnClickListener { showChairTransfer() }
        view.findViewById<Button>(R.id.confirm_chair_transfer).setOnClickListener {
            val password = view.findViewById<EditText>(R.id.transfer_current_password)
            if (password.text.isNullOrBlank()) {
                password.error = "Nhập mật khẩu hiện tại để xác nhận"
                password.requestFocus()
            } else {
                showTransferSuccess()
            }
        }
    }

    private fun showTransferSuccess() {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_success, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.transfer_success_continue).setOnClickListener {
            Toast.makeText(this, "Đã chuyển sang phiên Ban điều hành mẫu", Toast.LENGTH_SHORT).show()
            showAdminAccount()
        }
    }

    private fun showLeaveClubApproval() {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_leave_club_approval, container, false)
        container.removeAllViews(); container.addView(view)
        val member = members.first { it.studentId == "2403700010" }
        view.findViewById<TextView>(R.id.leave_approval_back).setOnClickListener { showAdminAccount() }
        view.findViewById<TextView>(R.id.cancel_leave_club_approval).setOnClickListener { showAdminAccount() }
        view.findViewById<TextView>(R.id.approve_leave_club).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xác nhận duyệt đơn")
                .setMessage("Duyệt đơn rời CLB của ${member.name}? Trạng thái tài khoản sẽ chuyển sang Đã rời.")
                .setNegativeButton("Kiểm tra lại", null)
                .setPositiveButton("Duyệt đơn") { _, _ ->
                    member.status = "left"
                    Toast.makeText(this, "Đã duyệt đơn xin rời CLB", Toast.LENGTH_SHORT).show()
                    showAdminAccount()
                }
                .show()
        }
    }

    private fun showRolePermission(member: Member) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_role_permission, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.role_permission_back).setOnClickListener { showDetail(member) }
        view.findViewById<TextView>(R.id.role_permission_member).text = "${member.name} · ${member.studentId} · Ban ${member.department}"
        val roleId = when (member.role) {
            "Trưởng ban" -> R.id.role_lead
            "Ban điều hành" -> R.id.role_board
            else -> R.id.role_member
        }
        view.findViewById<RadioGroup>(R.id.system_role_choices).check(roleId)
        view.findViewById<Button>(R.id.save_system_role).setOnClickListener {
            member.role = when (view.findViewById<RadioGroup>(R.id.system_role_choices).checkedRadioButtonId) {
                R.id.role_lead -> "Trưởng ban"
                R.id.role_board -> "Ban điều hành"
                else -> "Thành viên"
            }
            Toast.makeText(this, "Đã cập nhật phân quyền", Toast.LENGTH_SHORT).show()
            showDetail(member)
        }
    }

    private fun statusLabel(status: String) = when (status) {
        "pending" -> "Chờ duyệt"
        "left" -> "Đã rời"
        "locked" -> "Bị khóa"
        else -> "Hoạt động"
    }

    private fun showDetail(member: Member) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_member_detail, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { showList() }
        view.findViewById<TextView>(R.id.edit_member).setOnClickListener { showForm(member) }
        view.findViewById<TextView>(R.id.detail_avatar).text = member.name.split(" ").takeLast(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString("")
        view.findViewById<TextView>(R.id.detail_name).text = member.name
        view.findViewById<TextView>(R.id.detail_role).text = member.role
        view.findViewById<TextView>(R.id.detail_student_id).text = "Mã số sinh viên     ${member.studentId}"
        view.findViewById<TextView>(R.id.detail_email).text = "Email     ${member.email}"
        view.findViewById<TextView>(R.id.detail_phone).text = "Điện thoại     ${member.phone}"
        view.findViewById<TextView>(R.id.detail_department).text = "Ban     ${member.department}"
        view.findViewById<TextView>(R.id.detail_status).text = "Trạng thái     ${statusLabel(member.status)}"
        view.findViewById<TextView>(R.id.detail_registered).text = "Đã đăng ký\n${member.registered} sự kiện"
        view.findViewById<TextView>(R.id.detail_attended).text = "Đã tham gia\n${member.attended} sự kiện"
        view.findViewById<Button>(R.id.open_member_permissions).setOnClickListener { showRolePermission(member) }
    }

    private fun showForm(member: Member?) {
        editing = member != null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_member_form, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.form_title).text = if (editing) "Sửa thành viên" else "Thêm thành viên"
        view.findViewById<TextView>(R.id.form_back).setOnClickListener { if (member == null) showList() else showDetail(member) }
        val departments = listOf("Truyền thông", "Kỹ thuật", "Hậu cần", "Sự kiện")
        val roles = listOf("Thành viên", "Trưởng ban", "Ban điều hành")
        val departmentSpinner = view.findViewById<Spinner>(R.id.form_department)
        val roleSpinner = view.findViewById<Spinner>(R.id.form_role)
        departmentSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, departments)
        roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        view.findViewById<EditText>(R.id.form_name).setText(member?.name.orEmpty())
        view.findViewById<EditText>(R.id.form_student_id).setText(member?.studentId.orEmpty())
        view.findViewById<EditText>(R.id.form_email).setText(member?.email.orEmpty())
        view.findViewById<EditText>(R.id.form_phone).setText(member?.phone.orEmpty())
        if (member != null) {
            departmentSpinner.setSelection(departments.indexOf(member.department).coerceAtLeast(0))
            roleSpinner.setSelection(roles.indexOf(member.role).coerceAtLeast(0))
            view.findViewById<View>(R.id.form_password).visibility = View.GONE
            view.findViewById<View>(R.id.form_password_label).visibility = View.GONE
            view.findViewById<TextView>(R.id.form_status).text = "Trạng thái: ${statusLabel(member.status)}"
        } else {
            view.findViewById<View>(R.id.form_status).visibility = View.GONE
        }
        view.findViewById<Button>(R.id.save_member).setOnClickListener {
            val name = view.findViewById<EditText>(R.id.form_name).text.toString().trim()
            val studentId = view.findViewById<EditText>(R.id.form_student_id).text.toString().trim()
            val email = view.findViewById<EditText>(R.id.form_email).text.toString().trim()
            val phone = view.findViewById<EditText>(R.id.form_phone).text.toString().trim()
            val password = view.findViewById<EditText>(R.id.form_password).text.toString()
            val invalid = when {
                name.isBlank() -> R.id.form_name
                studentId.isBlank() -> R.id.form_student_id
                email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.id.form_email
                phone.isBlank() -> R.id.form_phone
                member == null && password.length < 8 -> R.id.form_password
                else -> null
            }
            if (invalid != null) {
                val field = view.findViewById<EditText>(invalid)
                field.error = if (invalid == R.id.form_password) "Mật khẩu cần ít nhất 8 ký tự" else "Vui lòng nhập thông tin hợp lệ"
                field.requestFocus()
                return@setOnClickListener
            }
            if (member == null) {
                val added = Member((members.maxOfOrNull { it.id } ?: 0) + 1, name, studentId, email, phone, departments[departmentSpinner.selectedItemPosition], roles[roleSpinner.selectedItemPosition])
                members.add(0, added); selectedMember = added
            } else {
                member.name = name; member.studentId = studentId; member.email = email; member.phone = phone
                member.department = departments[departmentSpinner.selectedItemPosition]; member.role = roles[roleSpinner.selectedItemPosition]
            }
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(view.windowToken, 0)
            Toast.makeText(this, if (editing) "Đã cập nhật thành viên" else "Đã thêm thành viên", Toast.LENGTH_SHORT).show()
            if (editing) showDetail(member!!) else showList()
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (bottomNav.visibility == View.GONE) {
            val back = screenBack
            if (back != null) back()
            else if (selectedMember != null && editing) showDetail(selectedMember!!) else showList()
        } else super.onBackPressed()
    }

}
