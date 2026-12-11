package com.example.blow_nexus

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.network.dto.MemberDetailDto
import com.example.blow_nexus.core.ui.launchWhenStarted
import com.example.blow_nexus.core.ui.toMessage
import com.example.blow_nexus.ui.admin.MembersEvent
import com.example.blow_nexus.ui.admin.MembersUiState
import com.example.blow_nexus.ui.admin.MembersViewModel
import com.example.blow_nexus.ui.events.EventsFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.Locale

private data class ClubNotice(
    val title: String,
    val body: String,
    val sender: String,
    val time: String,
    val recipient: String,
    val unread: Boolean = true,
    val push: Boolean = true,
)

private data class ClubTeam(
    val id: Int?,
    var name: String,
    var description: String,
    val members: MutableList<String>,
    val memberCount: Int,
    val leader: String,
    val roles: MutableMap<String, String> = mutableMapOf(),
)

private data class AttendanceEntry(
    val userId: Int,
    val name: String,
    val studentId: String,
    var present: Boolean,
    var checkInTime: String = "",
)

@SuppressLint("SetTextI18n")
class MainActivity : AppCompatActivity() {
    private val membersVm: MembersViewModel by viewModels {
        viewModelFactory { initializer { MembersViewModel(appContainer.membersRepository) } }
    }

    private val fallbackTeams = mutableListOf(
        ClubTeam(null, "Ban Truyền thông", "Trưởng ban: Nguyễn Minh Thư", mutableListOf("Trần Huỳnh Long", "Phạm Đăng Hoàng Thiên"), 48, "Nguyễn Minh Thư"),
        ClubTeam(null, "Ban Kỹ thuật", "Trưởng ban: Phạm Đăng Hoàng Thiên", mutableListOf("Phạm Đăng Hoàng Thiên", "Trần Thành Đạt"), 36, "Phạm Đăng Hoàng Thiên"),
        ClubTeam(null, "Ban Hậu cần", "Trưởng ban: Lê Hoàng Nam", mutableListOf("Hồ Ngọc Vân Anh"), 16, "Lê Hoàng Nam"),
        ClubTeam(null, "Ban Sự kiện", "Trưởng ban: Trần Nguyễn Phương Vy", mutableListOf("Trần Nguyễn Phương Vy"), 28, "Trần Nguyễn Phương Vy"),
    )

    private val attendanceEntries = mutableListOf(
        AttendanceEntry(1, "Trần Huỳnh Long", "2403700010", true, "07:56"),
        AttendanceEntry(2, "Phạm Đăng Hoàng Thiên", "2403700151", true, "07:58"),
        AttendanceEntry(3, "Hồ Ngọc Vân Anh", "2403700192", true, "07:59"),
        AttendanceEntry(4, "Trần Nguyễn Phương Vy", "2403700319", false),
        AttendanceEntry(5, "Trần Thành Đạt", "2403700251", false),
    )

    private lateinit var container: FrameLayout
    private lateinit var bottomNav: View
    private var selectedTeam: ClubTeam? = null
    private var activeScreen: String = "overview"
    private var memberListView: View? = null
    private var memberDetailView: View? = null
    private var memberFormView: View? = null
    private var teamsView: View? = null
    private var teamDetailView: View? = null
    private var editingMemberId: Int? = null

    private var attendanceQuery = ""
    private var attendanceFilter = "present"
    private var attendanceDataLoaded = false
    private var attendanceRegistered = 42
    private var attendancePresent = 34
    private var attendanceAbsent = 8
    private var statisticsFrom: String? = null
    private var statisticsTo: String? = null
    private var qrCountdown: CountDownTimer? = null
    private var screenBack: (() -> Unit)? = null
    private val otherPresentCount = 31
    private val otherAbsentCount = 6

    private var leaveApproved = false
    private var leaveAccountLocked = false
    private var noticeFilterUnread = false
    private var noticeDetailAdmin = false
    private var selectedNotice: ClubNotice? = null
    private val clubNotices = mutableListOf(
        ClubNotice("Đăng ký ban tổ chức workshop", "Cùng chuẩn bị cho workshop ngày 21/11. Đăng ký trước 18/11 nhé!", "Ban chủ nhiệm", "2 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Cập nhật địa điểm họp CLB", "Buổi họp ngày 25/11 sẽ diễn ra tại phòng B.204. Các bạn nhớ theo dõi lịch nhé!", "Ban sự kiện", "4 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Lịch họp CLB tháng 11", "Hẹn bạn lúc 18:00 ngày 25/11 tại phòng B.204.", "Ban sự kiện", "Hôm nay", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Chào mừng thành viên mới", "Cảm ơn bạn đã trở thành một phần của Blow Nexus.", "Ban chủ nhiệm", "12/11/2026", "Toàn câu lạc bộ · 128 thành viên", unread = false),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.clb.Session.bind(appContainer.session)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        container = findViewById(R.id.screen_container)
        bottomNav = findViewById(R.id.bottom_navigation)
        findViewById<View>(R.id.nav_overview).setOnClickListener { showOverview() }
        findViewById<View>(R.id.nav_teams).setOnClickListener { showTeams() }
        findViewById<View>(R.id.nav_events).setOnClickListener { showManagedEvents() }
        findViewById<View>(R.id.nav_notifications).setOnClickListener { showMemberNotices() }
        findViewById<View>(R.id.nav_profile).setOnClickListener { showAdminAccount() }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        launchWhenStarted {
            appContainer.session.events.collect { NexusActivity.restartToAuth(this@MainActivity, it) }
        }
        launchWhenStarted {
            membersVm.state.collect { state ->
                when (activeScreen) {
                    "teams" -> teamsView?.let { renderTeams(it, state) }
                    "team_detail" -> teamDetailView?.let { v -> selectedTeam?.let { renderTeamDetailMembers(v, it, state) } }
                    "members" -> memberListView?.let { renderMembers(it, state) }
                    "detail" -> memberDetailView?.let { renderMemberDetail(it, state) }
                    "form" -> memberFormView?.let { renderFormState(it, state) }
                }
            }
        }
        launchWhenStarted {
            membersVm.events.collect { event ->
                when (event) {
                    is MembersEvent.MemberSaved -> {
                        memberFormView?.let { v ->
                            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                                .hideSoftInputFromWindow(v.windowToken, 0)
                        }
                        Toast.makeText(
                            this@MainActivity,
                            if (event.isEdit) "Đã cập nhật thành viên" else "Đã thêm thành viên",
                            Toast.LENGTH_SHORT,
                        ).show()
                        if (event.isEdit) showDetail(event.member.id) else showList()
                    }
                    is MembersEvent.Error -> {
                        Toast.makeText(this@MainActivity, event.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        onBackPressedDispatcher.addCallback(this) {
            val attendanceBack = screenBack
            if (attendanceBack != null) {
                screenBack = null
                attendanceBack()
                return@addCallback
            }
            if (bottomNav.isGone) {
                when (activeScreen) {
                    "form" -> editingMemberId?.let { showDetail(it) } ?: showList()
                    "detail" -> showList()
                    "team_detail", "team_form", "team_members" -> showTeams()
                    "locked_account", "chair_transfer", "transfer_confirmation", "leave_admin", "leave_status" -> showAdminAccount()
                    "notice_compose", "notice_sent" -> showNoticeHistory()
                    "notice_detail" -> if (noticeDetailAdmin) showNoticeHistory() else showMemberNotices()
                    else -> showOverview()
                }
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        }
        membersVm.loadDepartments()
        membersVm.loadMembers(page = 1)
        showOverview()
    }

    private fun clearMemberScreenRefs() {
        teamsView = null
        teamDetailView = null
        memberListView = null
        memberDetailView = null
        memberFormView = null
    }

    private fun removeManagedEvents() {
        supportFragmentManager.findFragmentByTag(MANAGED_EVENTS_TAG)?.let { fragment ->
            supportFragmentManager.beginTransaction().remove(fragment).commitNow()
        }
    }

    /** Cùng danh sách/API sự kiện với thành viên; quyền trong Session sẽ mở thao tác quản trị. */
    private fun showManagedEvents() {
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "events_manage"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_events)
        if (supportFragmentManager.findFragmentByTag(MANAGED_EVENTS_TAG) != null) return
        container.removeAllViews()
        supportFragmentManager.beginTransaction()
            .replace(container.id, EventsFragment(), MANAGED_EVENTS_TAG)
            .commitNow()
    }

    private fun showOverview() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "overview"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_admin_overview, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<View>(R.id.overview_manage_teams).setOnClickListener { showTeams() }
        view.findViewById<View>(R.id.overview_compose_notice).setOnClickListener { showNoticeCompose() }
        view.findViewById<View>(R.id.overview_activity_stats).setOnClickListener { showAttendanceStatistics() }
        view.findViewById<View>(R.id.overview_all_events).setOnClickListener { showAttendanceEventDetail() }
    }

    private fun currentTeams(state: MembersUiState): List<ClubTeam> {
        if (state.departments.isEmpty()) return fallbackTeams
        return state.departments.map { d ->
            ClubTeam(
                id = d.id,
                name = d.name,
                description = d.description?.takeIf { it.isNotBlank() } ?: "Ban chuyên môn Blow Nexus",
                members = mutableListOf(),
                memberCount = d.memberCount,
                leader = "",
            )
        }
    }

    private fun showTeams() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "teams"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_teams)
        val view = layoutInflater.inflate(R.layout.qt_screen_teams, container, false)
        teamsView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.add_team).setOnClickListener { showTeamForm(null) }
        renderTeams(view, membersVm.state.value)
        membersVm.loadDepartments()
    }

    private fun renderTeams(view: View, state: MembersUiState) {
        val teams = currentTeams(state)
        val totalMembers = if (state.pagination.total > 0) state.pagination.total else teams.sumOf { it.memberCount }
        view.findViewById<TextView>(R.id.team_count).text = "$totalMembers thành viên · ${teams.size} ban chuyên môn"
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
        activeScreen = "team_form"
        clearMemberScreenRefs()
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
            if (name.isBlank()) {
                view.findViewById<EditText>(R.id.team_form_name).error = "Nhập tên ban"
                return@setOnClickListener
            }
            if (team == null) {
                fallbackTeams.add(ClubTeam(null, "Ban $name", description, mutableListOf(), 0, "Chưa có Trưởng ban"))
            } else {
                team.name = "Ban $name"
                team.description = description
            }
            Toast.makeText(this, if (team == null) "Đã tạo ban" else "Đã cập nhật ban", Toast.LENGTH_SHORT).show()
            showTeams()
        }
    }

    private fun showTeamDetail(team: ClubTeam) {
        activeScreen = "team_detail"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_detail, container, false)
        teamDetailView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_detail_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.team_detail_name).text = team.name
        view.findViewById<TextView>(R.id.team_detail_description).text = team.description.ifBlank { "Chưa có mô tả cho ban này." }
        view.findViewById<TextView>(R.id.edit_team).setOnClickListener { showTeamForm(team) }
        view.findViewById<TextView>(R.id.assign_member).setOnClickListener { showTeamMembers(team) }
        view.findViewById<Button>(R.id.open_team_member_list).setOnClickListener {
            membersVm.setDepartmentFilter(team.id, if (team.id != null) team.name else "Tất cả ban")
            showList()
        }
        if (team.id != null) {
            membersVm.setDepartmentFilter(team.id, team.name)
        }
        renderTeamDetailMembers(view, team, membersVm.state.value)
    }

    private fun positionLabel(position: String?) = when (position?.uppercase()) {
        "TRUONG_BAN", "LEADER" -> "Trưởng ban"
        "PHO_BAN", "DEPUTY" -> "Phó ban"
        else -> "Thành viên"
    }

    private fun renderTeamDetailMembers(view: View, team: ClubTeam, state: MembersUiState) {
        val list = view.findViewById<LinearLayout>(R.id.team_detail_members)
        list.removeAllViews()
        if (team.id != null) {
            if (state.loading && state.items.isEmpty()) {
                list.addView(TextView(this).apply {
                    text = "Đang tải thành viên..."
                    setTextColor(getColor(R.color.muted))
                    setPadding(4, 16, 4, 16)
                })
                return
            }
            if (state.items.isEmpty()) {
                list.addView(TextView(this).apply {
                    text = getString(R.string.empty_team_members)
                    setTextColor(getColor(R.color.muted))
                    setPadding(4, 16, 4, 16)
                })
                return
            }
            state.items.forEach { member ->
                val row = layoutInflater.inflate(R.layout.qt_item_team_member, list, false)
                val pos = member.departments.orEmpty().firstOrNull { it.id == team.id }?.position
                row.findViewById<TextView>(R.id.team_member_name).text = member.fullName
                row.findViewById<TextView>(R.id.team_member_role).text = team.roles[member.fullName] ?: positionLabel(pos)
                row.setOnClickListener { chooseTeamRole(team, member.fullName) }
                list.addView(row)
            }
            return
        }
        if (team.members.isEmpty()) {
            list.addView(TextView(this).apply {
                text = getString(R.string.empty_team_members)
                setTextColor(getColor(R.color.muted))
                setPadding(4, 16, 4, 16)
            })
        }
        team.members.forEach { name ->
            val row = layoutInflater.inflate(R.layout.qt_item_team_member, list, false)
            row.findViewById<TextView>(R.id.team_member_name).text = name
            row.findViewById<TextView>(R.id.team_member_role).text = teamRole(team, name)
            row.setOnClickListener { chooseTeamRole(team, name) }
            list.addView(row)
        }
    }

    private fun showTeamMembers(team: ClubTeam) {
        activeScreen = "team_members"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_members, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_members_back).setOnClickListener { showTeamDetail(team) }
        view.findViewById<TextView>(R.id.team_members_title).text = getString(R.string.team_members_title_format, team.name)
        val list = view.findViewById<LinearLayout>(R.id.assignable_member_list)
        membersVm.state.value.items.forEach { member ->
            val row = layoutInflater.inflate(R.layout.qt_item_assignable_member, list, false)
            val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
            row.findViewById<TextView>(R.id.assignable_name).text = member.fullName
            row.findViewById<TextView>(R.id.assignable_meta).text = getString(R.string.member_meta_format, member.studentId.orEmpty(), deptNames)
            val check = row.findViewById<CheckBox>(R.id.assignable_check)
            check.isChecked = team.members.contains(member.fullName)
            check.setOnCheckedChangeListener { _, checked ->
                if (checked && !team.members.contains(member.fullName)) {
                    team.members.add(member.fullName)
                    team.roles[member.fullName] = "Thành viên"
                }
                if (!checked) team.members.remove(member.fullName)
            }
            row.setOnClickListener { check.isChecked = !check.isChecked }
            list.addView(row)
        }
        view.findViewById<Button>(R.id.save_team_members).setOnClickListener { showTeamDetail(team) }
    }

    private fun teamRole(team: ClubTeam, name: String) =
        team.roles.getOrPut(name) { if (team.members.firstOrNull() == name) "Trưởng ban" else "Thành viên" }

    private fun chooseTeamRole(team: ClubTeam, name: String) {
        AlertDialog.Builder(this).setTitle("Vai trò · $name").setItems(arrayOf("Trưởng ban", "Phó ban", "Thành viên", "Gỡ khỏi ban")) { _, which ->
            when (which) {
                0 -> {
                    team.members.forEach { existing -> if (teamRole(team, existing) == "Trưởng ban") team.roles[existing] = "Thành viên" }
                    team.roles[name] = "Trưởng ban"
                    team.members.remove(name); team.members.add(0, name)
                }
                1 -> {
                    team.roles[name] = "Phó ban"
                    team.members.remove(name); team.members.add(if (team.members.isEmpty()) 0 else 1, name)
                }
                2 -> {
                    team.roles[name] = "Thành viên"
                    team.members.remove(name); team.members.add(name)
                }
                3 -> {
                    team.members.remove(name); team.roles.remove(name)
                }
            }
            showTeamDetail(team)
        }.show()
    }

    private fun showList() {
        screenBack = null
        activeScreen = "members"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_teams)
        val view = layoutInflater.inflate(R.layout.qt_screen_members, container, false)
        memberListView = view
        container.removeAllViews()
        container.addView(view)
        view.findViewById<TextView>(R.id.member_list_back).setOnClickListener {
            selectedTeam?.let { showTeamDetail(it) } ?: showTeams()
        }
        view.findViewById<TextView>(R.id.add_member).setOnClickListener { showForm(null) }
        view.findViewById<TextView>(R.id.member_section_title).text = "Danh sách thành viên"
        view.findViewById<TextView>(R.id.filter_department).setOnClickListener {
            val depts = membersVm.state.value.departments
            val labels = listOf("Tất cả ban") + depts.map { it.name }
            chooseFilter("Ban", labels) { idx ->
                if (idx == 0) membersVm.setDepartmentFilter(null, "Tất cả ban")
                else membersVm.setDepartmentFilter(depts[idx - 1].id, depts[idx - 1].name)
            }
        }
        view.findViewById<TextView>(R.id.filter_role).setOnClickListener {
            val labels = listOf("Tất cả vai trò", "Thành viên", "Ban điều hành", "Chủ nhiệm")
            val values = listOf(null, "member", "exec", "owner")
            chooseFilter("Vai trò", labels) { idx -> membersVm.setRoleFilter(values[idx]) }
        }
        view.findViewById<TextView>(R.id.filter_status).setOnClickListener {
            val labels = listOf("Tất cả trạng thái", "Hoạt động", "Chờ duyệt", "Đã rời", "Bị khóa")
            val values = listOf(null, "active", "pending", "left", "locked")
            chooseFilter("Trạng thái", labels) { idx -> membersVm.setStatusFilter(values[idx]) }
        }
        view.findViewById<TextView>(R.id.pagination).setOnClickListener {
            val pag = membersVm.state.value.pagination
            if (pag.totalPages <= 1) return@setOnClickListener
            val options = mutableListOf<Pair<String, () -> Unit>>()
            if (pag.page > 1) options.add("‹ Trang trước (${pag.page - 1})" to { membersVm.prevPage() })
            if (pag.page < pag.totalPages) options.add("Trang sau (${pag.page + 1}) ›" to { membersVm.nextPage() })
            if (options.isNotEmpty()) {
                chooseFilter("Chuyển trang", options.map { it.first }) { idx -> options[idx].second() }
            }
        }
        view.findViewById<EditText>(R.id.search_members).apply {
            setText(membersVm.state.value.query)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    membersVm.setQuery(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        renderMembers(view, membersVm.state.value)
        membersVm.loadMembers()
    }

    private fun renderMembers(screen: View, state: MembersUiState) {
        screen.findViewById<TextView>(R.id.filter_department).text = getString(R.string.dropdown_label_format, state.departmentName)
        screen.findViewById<TextView>(R.id.filter_role).text = getString(
            R.string.dropdown_label_format,
            state.role?.let { roleLabel(it) } ?: "Vai trò",
        )
        screen.findViewById<TextView>(R.id.filter_status).text = getString(
            R.string.dropdown_label_format,
            state.status?.let { statusLabel(it) } ?: "Tất cả",
        )

        val pag = state.pagination
        val statusSuffix = state.status?.let { statusLabel(it).lowercase() } ?: "trong CLB"
        screen.findViewById<TextView>(R.id.member_count).text = "${pag.total} thành viên $statusSuffix"
        screen.findViewById<TextView>(R.id.pagination).text =
            "Đang hiển thị ${state.items.size} / ${pag.total}    ‹  Trang ${pag.page}/${pag.totalPages}  ›"

        val list = screen.findViewById<LinearLayout>(R.id.member_list)
        list.removeAllViews()

        if (state.loading && state.items.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Đang tải danh sách thành viên..."
                setTextColor(getColor(R.color.muted)); textSize = 14f; setPadding(8, 22, 8, 22)
            })
            return
        }

        if (state.error != null && state.items.isEmpty()) {
            list.addView(TextView(this).apply {
                text = state.error.toMessage(this@MainActivity)
                setTextColor(getColor(R.color.danger)); textSize = 14f; setPadding(8, 22, 8, 12)
            })
            list.addView(Button(this).apply {
                text = "Thử lại"
                isAllCaps = false
                setOnClickListener { membersVm.loadMembers() }
            })
            return
        }

        if (state.items.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Không tìm thấy thành viên phù hợp"
                setTextColor(getColor(R.color.muted)); textSize = 14f; setPadding(8, 22, 8, 22)
            })
            return
        }

        state.items.forEach { member ->
            val card = layoutInflater.inflate(R.layout.qt_item_member, list, false)
            val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
            card.findViewById<TextView>(R.id.item_name).text = member.fullName
            card.findViewById<TextView>(R.id.item_meta).text = "${member.studentId.orEmpty()} · $deptNames"
            card.findViewById<TextView>(R.id.item_role).text = "${roleLabel(member.role)}   →"
            card.setOnClickListener { showDetail(member.id) }
            list.addView(card)
        }
    }

    private fun chooseFilter(title: String, options: List<String>, selected: (Int) -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setItems(options.toTypedArray()) { _, which -> selected(which) }.show()
    }

    private fun updateBottomNav(activeId: Int) {
        val navItems = listOf(
            Triple(R.id.nav_overview, R.id.icon_overview, R.id.label_overview),
            Triple(R.id.nav_teams, R.id.icon_teams, R.id.label_teams),
            Triple(R.id.nav_events, R.id.icon_events, R.id.label_events),
            Triple(R.id.nav_notifications, R.id.icon_notifications, R.id.label_notifications),
            Triple(R.id.nav_profile, R.id.icon_profile, R.id.label_profile),
        )
        navItems.forEach { (id, iconId, labelId) ->
            findViewById<View>(id).setBackgroundResource(if (id == activeId) R.drawable.nav_selected else android.R.color.transparent)
            val color = getColor(if (id == activeId) R.color.primary else R.color.muted)
            findViewById<ImageView>(iconId).setColorFilter(color)
            findViewById<TextView>(labelId).setTextColor(color)
        }
    }

    private fun showMemberNotices() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "member_notices"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_notifications)
        val view = layoutInflater.inflate(R.layout.tv_screen_notifications, container, false)
        container.removeAllViews(); container.addView(view)
        val all = view.findViewById<Button>(R.id.filter_all)
        val unread = view.findViewById<Button>(R.id.filter_unread)
        val list = view.findViewById<LinearLayout>(R.id.notice_list)
        fun render() {
            all.backgroundTintList = ColorStateList.valueOf(getColor(if (!noticeFilterUnread) R.color.primary else R.color.chip_bg))
            all.setTextColor(getColor(if (!noticeFilterUnread) R.color.white else R.color.primary))
            unread.backgroundTintList = ColorStateList.valueOf(getColor(if (noticeFilterUnread) R.color.primary else R.color.chip_bg))
            unread.setTextColor(getColor(if (noticeFilterUnread) R.color.white else R.color.primary))
            unread.text = "Chưa đọc · ${clubNotices.count { it.unread }}"
            renderNoticeCards(list, clubNotices.filter { !noticeFilterUnread || it.unread }, false)
        }
        all.setOnClickListener { noticeFilterUnread = false; render() }
        unread.setOnClickListener { noticeFilterUnread = true; render() }
        view.findViewById<TextView>(R.id.mark_all_read).setOnClickListener {
            clubNotices.indices.forEach { i -> clubNotices[i] = clubNotices[i].copy(unread = false) }
            render()
        }
        view.findViewById<TextView>(R.id.open_admin_notice_history).setOnClickListener { showNoticeHistory() }
        render()
    }

    private fun renderNoticeCards(list: LinearLayout, items: List<ClubNotice>, admin: Boolean, query: String = "") {
        list.removeAllViews()
        val filtered = items.filter { it.title.contains(query, true) || it.body.contains(query, true) }
        if (filtered.isEmpty()) {
            list.addView(TextView(this).apply {
                text = getString(R.string.notification_empty)
                setTextColor(getColor(R.color.muted))
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(12, 32, 12, 32)
            })
            return
        }
        filtered.forEach { notice ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = AppCompatResources.getDrawable(
                    this@MainActivity,
                    if (notice.unread && !admin) R.drawable.notice_tint_bg else R.drawable.card_bg,
                )
                setPadding(dp(16), dp(15), dp(16), dp(15))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
            }
            card.addView(TextView(this).apply {
                text = (if (notice.unread && !admin) "•  " else "") + notice.title
                setTextColor(getColor(R.color.ink))
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
            })
            card.addView(TextView(this).apply {
                text = notice.body
                setTextColor(getColor(R.color.muted))
                textSize = 12f
                setPadding(0, dp(7), 0, 0)
            })
            card.addView(TextView(this).apply {
                text = "${notice.time} · ${notice.sender}"
                setTextColor(getColor(R.color.primary))
                textSize = 10f
                setPadding(0, dp(7), 0, 0)
            })
            card.setOnClickListener {
                val index = clubNotices.indexOf(notice)
                if (index >= 0) clubNotices[index] = notice.copy(unread = false)
                val updated = notice.copy(unread = false)
                selectedNotice = updated
                showNoticeDetail(updated, admin)
            }
            list.addView(card)
        }
    }

    private fun showNoticeCompose() {
        activeScreen = "notice_compose"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_compose, container, false)
        container.removeAllViews(); container.addView(view)
        val recipients = listOf(
            "Toàn câu lạc bộ · 128 thành viên",
            "Ban Truyền thông · 48 thành viên",
            "Ban Kỹ thuật · 36 thành viên",
            "Ban Sự kiện · 28 thành viên",
            "Ban Hậu cần · 16 thành viên",
        )
        val spinner = view.findViewById<Spinner>(R.id.compose_recipient)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, recipients)
        val audienceLabel = view.findViewById<TextView>(R.id.compose_audience)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, row: View?, position: Int, id: Long) {
                val count = listOf(128, 48, 36, 28, 16)[position]
                audienceLabel.text = "Sẵn sàng gửi đến $count thành viên"
            }
        }
        view.findViewById<TextView>(R.id.compose_back).setOnClickListener { showNoticeHistory() }
        view.findViewById<Button>(R.id.compose_send).setOnClickListener {
            val title = view.findViewById<EditText>(R.id.compose_title).text.toString().trim()
            val body = view.findViewById<EditText>(R.id.compose_body).text.toString().trim()
            if (title.isBlank()) {
                view.findViewById<EditText>(R.id.compose_title).error = "Nhập tiêu đề"
                return@setOnClickListener
            }
            if (body.isBlank()) {
                view.findViewById<EditText>(R.id.compose_body).error = "Nhập nội dung thông báo"
                return@setOnClickListener
            }
            val notice = ClubNotice(
                title,
                body,
                "Ban chủ nhiệm",
                "Vừa xong",
                recipients[spinner.selectedItemPosition],
                push = view.findViewById<CheckBox>(R.id.compose_push).isChecked,
            )
            clubNotices.add(0, notice)
            selectedNotice = notice
            showNoticeSent(notice)
        }
    }

    private fun showNoticeHistory() {
        screenBack = null
        activeScreen = "notice_history"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_notifications)
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_history, container, false)
        container.removeAllViews(); container.addView(view)
        val list = view.findViewById<LinearLayout>(R.id.history_list)
        val search = view.findViewById<EditText>(R.id.history_search)
        view.findViewById<Button>(R.id.history_compose).setOnClickListener { showNoticeCompose() }
        fun render() {
            view.findViewById<TextView>(R.id.history_heading).text = getString(R.string.notification_history_heading, clubNotices.size)
            renderNoticeCards(list, clubNotices, true, search.text.toString())
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()
    }

    private fun showNoticeDetail(notice: ClubNotice, admin: Boolean) {
        activeScreen = "notice_detail"
        noticeDetailAdmin = admin
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_detail, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.detail_title).text = notice.title
        view.findViewById<TextView>(R.id.detail_body).text = notice.body
        view.findViewById<TextView>(R.id.detail_meta).text = "${notice.time} · ${notice.sender}"
        view.findViewById<TextView>(R.id.detail_audience).text =
            "Đã gửi đến ${notice.recipient}. ${if (notice.push) "Đã bật thông báo đẩy." else "Chỉ lưu trên bảng tin nội bộ."}"
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { if (admin) showNoticeHistory() else showMemberNotices() }
        view.findViewById<Button>(R.id.detail_history).text = if (admin) "Về lịch sử thông báo" else "Về bảng tin thông báo"
        view.findViewById<Button>(R.id.detail_history).setOnClickListener { if (admin) showNoticeHistory() else showMemberNotices() }
    }

    private fun showNoticeSent(notice: ClubNotice) {
        activeScreen = "notice_sent"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_sent, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.sent_title).text = notice.title
        view.findViewById<TextView>(R.id.sent_body).text = notice.body
        view.findViewById<TextView>(R.id.sent_count).text = "Đến ${notice.recipient}"
        view.findViewById<TextView>(R.id.sent_back).setOnClickListener { showNoticeHistory() }
        view.findViewById<Button>(R.id.sent_history).setOnClickListener { showNoticeHistory() }
        view.findViewById<Button>(R.id.sent_compose_again).setOnClickListener { showNoticeCompose() }
    }

    private fun showAdminAccount() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "admin_account"
        clearMemberScreenRefs()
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
        view.findViewById<Button>(R.id.open_leave_request).setOnClickListener { showLeaveRequestAdmin() }
    }

    private fun showLeaveRequestStatus() {
        activeScreen = "leave_status"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_member_leave_pending, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.leave_status_title).text = if (leaveApproved) "Đơn đã được duyệt" else "Đơn đang chờ duyệt"
        view.findViewById<TextView>(R.id.leave_status_step).text = if (leaveApproved) "2. Ban chủ nhiệm xem xét · Đã duyệt" else "2. Ban chủ nhiệm xem xét · Đang chờ"
        view.findViewById<TextView>(R.id.leave_status_account).text = if (leaveAccountLocked) "Tài khoản CLB đã bị khóa" else "Tài khoản vẫn đang hoạt động"
        view.findViewById<TextView>(R.id.leave_status_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.leave_status_profile).setOnClickListener { showAdminAccount() }
    }

    private fun showLeaveRequestAdmin() {
        activeScreen = "leave_admin"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_leave_club_admin, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.leave_admin_status).text = when {
            leaveAccountLocked -> "Tài khoản đã khóa"
            leaveApproved -> "Đơn rời CLB đã được duyệt"
            else -> "Đang hoạt động · Đơn xin rời CLB đang chờ"
        }
        view.findViewById<TextView>(R.id.leave_admin_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.leave_admin_member_view).setOnClickListener { showLeaveRequestStatus() }
        view.findViewById<Button>(R.id.leave_admin_approve).apply {
            text = if (leaveApproved) "Đơn đã được duyệt" else "Duyệt đơn rời CLB"
            isEnabled = !leaveApproved
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Duyệt đơn rời CLB")
                    .setMessage("Xác nhận thành viên đã bàn giao công việc và duyệt đơn?")
                    .setNegativeButton("Quay lại", null)
                    .setPositiveButton("Duyệt đơn") { _, _ -> leaveApproved = true; leaveAccountLocked = true; showLeaveRequestAdmin() }
                    .show()
            }
        }
        view.findViewById<Button>(R.id.leave_admin_lock).setOnClickListener {
            AlertDialog.Builder(this@MainActivity)
                .setTitle("Khóa tài khoản")
                .setMessage("Tài khoản bị chặn đăng nhập. Đơn xin rời CLB vẫn giữ trạng thái hiện tại.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Khóa tài khoản") { _, _ -> leaveAccountLocked = true; showLeaveRequestAdmin() }
                .show()
        }
    }

    private fun showLockedAccount() {
        activeScreen = "locked_account"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_locked_account, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.locked_account_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.locked_account_home).setOnClickListener { showAdminAccount() }
    }

    private fun showChairTransfer() {
        activeScreen = "chair_transfer"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.chair_transfer_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.chair_transfer_continue).setOnClickListener { showTransferConfirmation() }
    }

    private fun showTransferConfirmation() {
        activeScreen = "transfer_confirmation"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_confirmation, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.transfer_confirmation_back).setOnClickListener { showChairTransfer() }
    }

    private fun showRolePermission(member: MemberDetailDto) {
        activeScreen = "role_permission"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_role_permission, container, false)
        container.removeAllViews(); container.addView(view)
        val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
        view.findViewById<TextView>(R.id.role_permission_back).setOnClickListener { showDetail(member.id) }
        view.findViewById<TextView>(R.id.role_permission_member).text = "${member.fullName} · ${member.studentId.orEmpty()} · $deptNames"
        val roleId = when (member.role) {
            "owner" -> R.id.role_board
            "exec" -> R.id.role_board
            else -> R.id.role_member
        }
        view.findViewById<RadioGroup>(R.id.system_role_choices).check(roleId)
        view.findViewById<Button>(R.id.save_system_role).setOnClickListener {
            Toast.makeText(this, "Phân quyền hệ thống sẽ nối API ở T8", Toast.LENGTH_SHORT).show()
            showDetail(member.id)
        }
    }

    private fun roleLabel(role: String) = when (role) {
        "owner" -> "Chủ nhiệm"
        "exec" -> "Ban điều hành"
        else -> "Thành viên"
    }

    private fun statusLabel(status: String) = when (status) {
        "pending" -> "Chờ duyệt"
        "left" -> "Đã rời"
        "locked" -> "Bị khóa"
        else -> "Hoạt động"
    }

    private fun showDetail(memberId: Int) {
        activeScreen = "detail"
        clearMemberScreenRefs()
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_member_detail, container, false)
        memberDetailView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { showList() }
        view.findViewById<TextView>(R.id.detail_name).text = "Đang tải..."
        membersVm.loadMemberDetail(memberId)
        renderMemberDetail(view, membersVm.state.value)
    }

    private fun renderMemberDetail(view: View, state: MembersUiState) {
        val member = state.selectedDetail
        if (state.detailLoading && member == null) {
            view.findViewById<TextView>(R.id.detail_name).text = "Đang tải thông tin..."
            return
        }
        if (state.detailError != null && member == null) {
            view.findViewById<TextView>(R.id.detail_name).text = state.detailError.toMessage(this)
            return
        }
        if (member == null) return

        val initials = member.fullName.trim().split(Regex("\\s+"))
            .takeLast(2).mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
            .joinToString("").ifBlank { "TV" }
        val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
        val registered = member.attendanceSummary?.registered ?: 0
        val attended = member.attendanceSummary?.attended ?: 0

        view.findViewById<TextView>(R.id.edit_member).setOnClickListener { showForm(member) }
        view.findViewById<TextView>(R.id.detail_avatar).text = initials
        view.findViewById<TextView>(R.id.detail_name).text = member.fullName
        view.findViewById<TextView>(R.id.detail_role).text = roleLabel(member.role)
        view.findViewById<TextView>(R.id.detail_student_id).text = "Mã số sinh viên     ${member.studentId ?: "—"}"
        view.findViewById<TextView>(R.id.detail_email).text = "Email     ${member.email}"
        view.findViewById<TextView>(R.id.detail_phone).text = "Điện thoại     ${member.phone ?: "Chưa cập nhật"}"
        view.findViewById<TextView>(R.id.detail_department).text = "Ban     $deptNames"
        view.findViewById<TextView>(R.id.detail_status).text = "Trạng thái     ${statusLabel(member.status)}"
        view.findViewById<TextView>(R.id.detail_registered).text = "Đã đăng ký\n$registered sự kiện"
        view.findViewById<TextView>(R.id.detail_attended).text = "Đã tham gia\n$attended sự kiện"
        view.findViewById<Button>(R.id.open_member_permissions).setOnClickListener { showRolePermission(member) }
    }

    private fun showForm(member: MemberDetailDto?) {
        activeScreen = "form"
        clearMemberScreenRefs()
        editingMemberId = member?.id
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_member_form, container, false)
        memberFormView = view
        container.removeAllViews(); container.addView(view)

        val isEdit = member != null
        view.findViewById<TextView>(R.id.form_title).text = if (isEdit) "Sửa thành viên" else "Thêm thành viên"
        view.findViewById<TextView>(R.id.form_back).setOnClickListener {
            if (member == null) showList() else showDetail(member.id)
        }

        val deptList = membersVm.state.value.departments
        val deptLabels = listOf("Chưa phân ban") + deptList.map { it.name }
        val roleLabels = listOf("Thành viên", "Ban điều hành", "Chủ nhiệm")
        val roleCodes = listOf("member", "exec", "owner")

        val departmentSpinner = view.findViewById<Spinner>(R.id.form_department)
        val roleSpinner = view.findViewById<Spinner>(R.id.form_role)
        departmentSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, deptLabels)
        roleSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roleLabels)

        view.findViewById<EditText>(R.id.form_name).setText(member?.fullName.orEmpty())
        view.findViewById<EditText>(R.id.form_student_id).setText(member?.studentId.orEmpty())
        view.findViewById<EditText>(R.id.form_email).setText(member?.email.orEmpty())
        view.findViewById<EditText>(R.id.form_phone).setText(member?.phone.orEmpty())

        if (member != null) {
            val firstDeptId = member.departments.orEmpty().firstOrNull()?.id
            val deptIdx = if (firstDeptId != null) deptList.indexOfFirst { it.id == firstDeptId } + 1 else 0
            departmentSpinner.setSelection(deptIdx.coerceAtLeast(0))
            departmentSpinner.isEnabled = false
            roleSpinner.setSelection(roleCodes.indexOf(member.role).coerceAtLeast(0))
            roleSpinner.isEnabled = false
            view.findViewById<View>(R.id.form_password).visibility = View.GONE
            view.findViewById<View>(R.id.form_password_label).visibility = View.GONE
            view.findViewById<TextView>(R.id.form_status).text = "Trạng thái: ${statusLabel(member.status)}"
        } else {
            val selectedDeptId = membersVm.state.value.departmentId
            if (selectedDeptId != null) {
                val idx = deptList.indexOfFirst { it.id == selectedDeptId } + 1
                if (idx > 0) departmentSpinner.setSelection(idx)
            }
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
                phone.isNotBlank() && !Regex("^(0|\\+84)\\d{8,10}$").matches(phone) -> R.id.form_phone
                member == null && password.length < 8 -> R.id.form_password
                else -> null
            }
            if (invalid != null) {
                val field = view.findViewById<EditText>(invalid)
                field.error = when (invalid) {
                    R.id.form_password -> "Mật khẩu cần ít nhất 8 ký tự"
                    R.id.form_phone -> "Số điện thoại bắt đầu bằng 0 hoặc +84"
                    else -> "Vui lòng nhập thông tin hợp lệ"
                }
                field.requestFocus()
                return@setOnClickListener
            }

            if (member == null) {
                val deptPos = departmentSpinner.selectedItemPosition
                val deptIds = if (deptPos > 0 && deptPos - 1 < deptList.size) listOf(deptList[deptPos - 1].id) else emptyList()
                val roleCode = roleCodes.getOrElse(roleSpinner.selectedItemPosition) { "member" }
                membersVm.createMember(
                    fullName = name,
                    studentId = studentId,
                    email = email,
                    phone = phone.takeIf { it.isNotBlank() },
                    password = password,
                    role = roleCode,
                    departmentIds = deptIds,
                )
            } else {
                membersVm.updateMember(
                    id = member.id,
                    fullName = name,
                    studentId = studentId,
                    email = email,
                    phone = phone.takeIf { it.isNotBlank() },
                )
            }
        }
        renderFormState(view, membersVm.state.value)
    }

    private fun renderFormState(view: View, state: MembersUiState) {
        val btn = view.findViewById<Button>(R.id.save_member)
        btn.isEnabled = !state.saving
        btn.text = if (state.saving) "Đang lưu..." else "Lưu thành viên"
    }

    private fun showAttendanceEventDetail() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = { showOverview() }
        activeScreen = "attendance_event"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_events)
        val view = layoutInflater.inflate(R.layout.qt_screen_event_detail_attendance, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.event_detail_back).setOnClickListener { showOverview() }
        view.findViewById<TextView>(R.id.open_attendance_qr).setOnClickListener { showAttendanceQr() }
        view.findViewById<TextView>(R.id.open_attendance_list).setOnClickListener { showAttendanceList() }
        view.findViewById<TextView>(R.id.open_event_management).setOnClickListener { showManagedEvents() }
    }

    private fun showAttendanceQr() {
        screenBack = { showAttendanceEventDetail() }
        qrCountdown?.cancel()
        activeScreen = "attendance_qr"
        clearMemberScreenRefs()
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
                val bitmap = createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
                for (y in 0 until matrix.height) {
                    for (x in 0 until matrix.width) {
                        bitmap[x, y] = if (matrix[x, y]) Color.BLACK else Color.WHITE
                    }
                }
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

            override fun onFinish() {
                label.text = "Mã QR đã hết hạn · Tạo lại mã"
            }
        }.start()
    }

    private fun showAttendanceList() {
        qrCountdown?.cancel()
        screenBack = { showAttendanceEventDetail() }
        activeScreen = "attendance_list"
        clearMemberScreenRefs()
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
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    attendanceQuery = s?.toString().orEmpty()
                    renderAttendanceList(view)
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        view.findViewById<TextView>(R.id.manual_attendance_action).setOnClickListener { showManualAttendanceDialog(view) }
        renderAttendanceList(view)
        loadAttendanceList(view)
    }

    private fun currentPresentCount() =
        if (attendanceDataLoaded) attendancePresent else otherPresentCount + attendanceEntries.count { it.present }

    private fun currentAbsentCount() =
        if (attendanceDataLoaded) attendanceAbsent else otherAbsentCount + attendanceEntries.count { !it.present }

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
                    attendanceEntries.add(
                        AttendanceEntry(
                            userId,
                            row.optString("full_name").ifBlank { "Thành viên #$userId" },
                            row.optString("student_id").ifBlank { userId.toString() },
                            true,
                            row.optString("checked_in_at"),
                        ),
                    )
                }
                val absent = data.getJSONArray("absent")
                for (index in 0 until absent.length()) {
                    val row = absent.getJSONObject(index)
                    val userId = row.getInt("user_id")
                    attendanceEntries.add(
                        AttendanceEntry(
                            userId,
                            row.optString("full_name").ifBlank { "Thành viên #$userId" },
                            row.optString("student_id").ifBlank { userId.toString() },
                            false,
                        ),
                    )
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
                background = AppCompatResources.getDrawable(this@MainActivity, R.drawable.card_bg)
            }
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            row.minHeight = dp(62)
            rows.addView(row, params)
            if (!entry.present) row.setOnClickListener { confirmManualAttendance(entry, screen) }
        }
        screen.findViewById<TextView>(R.id.attendance_list_footer).text =
            "Hiển thị ${filtered.size} / ${if (attendanceFilter == "present") present else absent}  ·  ${if (attendanceDataLoaded) "Dữ liệu trực tiếp" else "Dữ liệu mẫu · chưa kết nối API"}"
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
                    } else {
                        Toast.makeText(this, apiError(body, status), Toast.LENGTH_LONG).show()
                    }
                }
            }
            .show()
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

    private fun showAttendanceStatistics() {
        qrCountdown?.cancel()
        screenBack = { showOverview() }
        activeScreen = "attendance_statistics"
        clearMemberScreenRefs()
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_attendance_statistics, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.statistics_back).setOnClickListener { showOverview() }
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
                screen.findViewById<TextView>(R.id.statistics_events_count).text = "${rows.length()}\nĐã tổ chức"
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
                        text = "$name · ${String.format(Locale.US, "%.0f", rate)}%\n$attended/$registered sự kiện có mặt"
                        textSize = 13f
                        setTextColor(getColor(R.color.ink))
                        setPadding(dp(8), dp(8), dp(8), dp(8))
                    })
                }
                if (rows.length() == 0) {
                    memberRows.addView(TextView(this).apply { text = "Chưa có dữ liệu thành viên"; setPadding(dp(8), dp(12), dp(8), dp(12)) })
                }
            } catch (_: Exception) {
                memberRows.addView(TextView(this).apply { text = "Dữ liệu thống kê thành viên không hợp lệ"; setPadding(dp(8), dp(12), dp(8), dp(12)) })
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val MANAGED_EVENTS_TAG = "managed_events"
    }

    override fun onDestroy() {
        qrCountdown?.cancel()
        super.onDestroy()
    }
}
