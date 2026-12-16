package com.example.blow_nexus
import android.graphics.Bitmap
import android.graphics.Color
import android.os.CountDownTimer
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.network.dto.DepartmentMemberDto
import com.example.blow_nexus.core.network.dto.MemberDetailDto
import com.example.blow_nexus.core.network.dto.MemberItemDto
import com.example.blow_nexus.core.network.dto.LeaveRequestDto
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.ui.LocalPushHelper
import com.example.blow_nexus.core.ui.launchWhenStarted
import com.example.blow_nexus.core.ui.toMessage
import com.example.blow_nexus.ui.admin.MembersEvent
import com.example.blow_nexus.ui.admin.MembersUiState
import com.example.blow_nexus.ui.admin.MembersViewModel
import com.example.blow_nexus.ui.events.EventsFragment
import com.example.blow_nexus.ui.notifications.ClubAnnouncement
import com.example.blow_nexus.ui.notifications.NotificationsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

private data class ClubTeam(
    val id: Int?,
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

class MainActivity : AppCompatActivity() {
    private val membersVm: MembersViewModel by viewModels {
        viewModelFactory { initializer { MembersViewModel(appContainer.membersRepository) } }
    }
    private val notificationsVm: NotificationsViewModel by viewModels()
    private lateinit var container: FrameLayout
    private lateinit var bottomNav: View
    private var selectedTeam: ClubTeam? = null
    private val attendanceEntries = mutableListOf(
        AttendanceEntry(1, "Tr?n Hu?nh Long", "2403700010", true, "07:56"),
        AttendanceEntry(2, "Ph?m ??ng Ho?ng Thi?n", "2403700151", true, "07:58"),
        AttendanceEntry(3, "H? Ng?c V?n Anh", "2403700192", true, "07:59"),
        AttendanceEntry(4, "Tr?n Nguy?n Ph??ng Vy", "2403700319", false),
        AttendanceEntry(5, "Tr?n Th?nh ??t", "2403700251", false)
    )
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
    private var transferCandidates: List<MemberItemDto> = emptyList()
    private var selectedTransferCandidate: MemberItemDto? = null
    private val otherPresentCount = 31
    private val otherAbsentCount = 6

    private var activeScreen: String = "teams"
    private var memberListView: View? = null
    private var memberDetailView: View? = null
    private var memberFormView: View? = null
    private var teamsView: View? = null
    private var teamDetailView: View? = null
    private var teamFormView: View? = null
    private var teamMembersView: View? = null
    private var rolePermissionView: View? = null
    private var rolePermissionMember: MemberDetailDto? = null
    private var roleRevokedDialogShown = false
    private val selectedAssignableUserIds = mutableSetOf<Int>()
    private var editingMemberId: Int? = null
    private var selectedLeaveRequest: LeaveRequestDto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.clb.Session.bind(appContainer.session)

        // Chặn thành viên thường hoặc tài khoản chưa duyệt (pending) truy cập giao diện quản trị.
        if (!appContainer.session.isLoggedIn || !appContainer.session.isAdmin) {
            Toast.makeText(this, R.string.error_not_admin, Toast.LENGTH_LONG).show()
            NexusActivity.restartToAuth(this)
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        LocalPushHelper.requestPermissionIfNeeded(this)
        container = findViewById(R.id.screen_container)
        bottomNav = findViewById(R.id.bottom_navigation)
        findViewById<View>(R.id.nav_teams).setOnClickListener { showTeams() }
        findViewById<View>(R.id.nav_profile).setOnClickListener { showAdminAccount() }
        findViewById<View>(R.id.nav_overview).setOnClickListener { showAdminOverview() }
        findViewById<View>(R.id.nav_events).setOnClickListener { showManagedEvents() }
        findViewById<View>(R.id.nav_notifications).setOnClickListener { showAdminNotifications() }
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
                    "team_detail" -> teamDetailView?.let { v -> selectedTeam?.let { renderTeamDetail(v, it, state) } }
                    "team_form" -> teamFormView?.let { renderTeamFormState(it, state) }
                    "team_members" -> teamMembersView?.let { v -> selectedTeam?.let { renderTeamMembers(v, it, state) } }
                    "members" -> memberListView?.let { renderMembers(it, state) }
                    "detail" -> memberDetailView?.let { renderMemberDetail(it, state) }
                    "form" -> memberFormView?.let { renderFormState(it, state) }
                    "role_permission" -> rolePermissionView?.let { renderRolePermissionState(it, state) }
                }
            }
        }
        launchWhenStarted {
            membersVm.events.collect { event ->
                when (event) {
                    is MembersEvent.MemberSaved -> {
                        memberFormView?.let { v ->
                            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                                .hideSoftInputFromWindow(v.windowToken, 0)
                        }
                        Toast.makeText(
                            this@MainActivity,
                            if (event.isEdit) "Đã cập nhật thành viên" else "Đã thêm thành viên",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (event.isEdit) showDetail(event.member.id) else showList()
                    }
                    is MembersEvent.MemberRoleUpdated -> {
                        Toast.makeText(this@MainActivity, event.message, Toast.LENGTH_SHORT).show()
                        showDetail(event.member.id)
                    }
                    is MembersEvent.DepartmentSaved -> {
                        teamFormView?.let { v ->
                            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                                .hideSoftInputFromWindow(v.windowToken, 0)
                        }
                        Toast.makeText(
                            this@MainActivity,
                            if (event.isEdit) "Đã cập nhật ban" else "Đã tạo ban mới",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (event.isEdit) {
                            val updated = ClubTeam(
                                id = event.department.id,
                                name = event.department.name,
                                description = event.department.description.orEmpty(),
                                members = mutableListOf(),
                                memberCount = event.department.memberCount,
                                leader = "",
                            )
                            selectedTeam = updated
                            showTeamDetail(updated)
                        } else {
                            showTeams()
                        }
                    }
                    is MembersEvent.DepartmentDeleted -> {
                        selectedTeam = null
                        Toast.makeText(this@MainActivity, "Đã xóa ban", Toast.LENGTH_SHORT).show()
                        showTeams()
                    }
                    is MembersEvent.DepartmentMembersSynced -> {
                        val msg = if (event.added == 0 && event.removed == 0) {
                            "Không có thay đổi thành viên"
                        } else {
                            "Đã cập nhật thành viên ban (+${event.added}, -${event.removed})"
                        }
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        if (activeScreen == "team_members") {
                            selectedTeam?.let { showTeamDetail(it) } ?: showTeams()
                        }
                    }
                    is MembersEvent.DepartmentMemberPositionUpdated -> {
                        Toast.makeText(
                            this@MainActivity,
                            "Đã gán chức vụ ${positionLabel(event.member.position)} cho ${event.member.fullName}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is MembersEvent.DepartmentMemberRemoved -> {
                        Toast.makeText(this@MainActivity, "Đã gỡ thành viên khỏi ban", Toast.LENGTH_SHORT).show()
                    }
                    is MembersEvent.Error -> {
                        Toast.makeText(this@MainActivity, event.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        membersVm.loadDepartments()
        membersVm.loadMembers(page = 1)
        showAdminOverview()
    }

    private fun currentTeams(state: MembersUiState): List<ClubTeam> {
        return state.departments.map { d ->
            ClubTeam(
                id = d.id,
                name = d.name,
                description = d.description.orEmpty(),
                members = mutableListOf(),
                memberCount = d.memberCount,
                leader = "",
            )
        }
    }

    private fun removeManagedEvents() {
        supportFragmentManager.findFragmentByTag(MANAGED_EVENTS_TAG)?.let { fragment ->
            supportFragmentManager.beginTransaction().remove(fragment).commitNow()
        }
    }

    /** Dùng chung danh sách/API sự kiện, trong khi thanh tab Ban chủ nhiệm vẫn được giữ lại. */
    private fun showManagedEvents() {
        qrCountdown?.cancel()
        screenBack = { showTeams() }
        activeScreen = "events_manage"
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_events)
        if (supportFragmentManager.findFragmentByTag(MANAGED_EVENTS_TAG) != null) return
        container.removeAllViews()
        supportFragmentManager.beginTransaction()
            .replace(container.id, EventsFragment(), MANAGED_EVENTS_TAG)
            .commitNow()
    }

    private fun showTeams() {
        removeManagedEvents()
        screenBack = null
        activeScreen = "teams"
        memberListView = null; memberDetailView = null; memberFormView = null; teamDetailView = null; teamFormView = null; teamMembersView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_teams)
        val view = layoutInflater.inflate(R.layout.qt_screen_teams, container, false)
        teamsView = view
        container.removeAllViews(); container.addView(view)
        val addTeamBtn = view.findViewById<TextView>(R.id.add_team)
        addTeamBtn.visibility = if (appContainer.session.isOwner) View.VISIBLE else View.GONE
        addTeamBtn.setOnClickListener { showTeamForm(null) }
        renderTeams(view, membersVm.state.value)
        membersVm.loadDepartments()
    }

    private fun renderTeams(view: View, state: MembersUiState) {
        val teams = currentTeams(state)
        val totalMembers = if (state.pagination.total > 0) state.pagination.total else teams.sumOf { it.memberCount }
        view.findViewById<TextView>(R.id.team_count).text = "$totalMembers thành viên · ${teams.size} ban chuyên môn"
        val list = view.findViewById<LinearLayout>(R.id.team_list)
        list.removeAllViews()
        if (state.departmentsLoading && teams.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Đang tải danh sách ban..."
                setTextColor(getColor(R.color.muted))
                setPadding(4, 24, 4, 24)
            })
            return
        }
        if (state.departmentsError != null && teams.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "${state.departmentsError.toMessage(this@MainActivity)}\nChạm để thử lại"
                setTextColor(getColor(R.color.danger))
                setPadding(4, 24, 4, 24)
                setOnClickListener { membersVm.loadDepartments() }
            })
            return
        }
        if (teams.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Chưa có ban chuyên môn nào"
                setTextColor(getColor(R.color.muted))
                setPadding(4, 24, 4, 24)
            })
            return
        }
        teams.forEach { team ->
            val card = layoutInflater.inflate(R.layout.qt_item_team, list, false)
            card.findViewById<TextView>(R.id.team_name).text = team.name
            card.findViewById<TextView>(R.id.team_summary).text = team.description.ifBlank { "Ban chuyên môn Blow Nexus" }
            card.findViewById<TextView>(R.id.team_member_count).text = team.memberCount.toString()
            card.setOnClickListener { selectedTeam = team; showTeamDetail(team) }
            list.addView(card)
        }
    }

    private fun showTeamForm(team: ClubTeam?) {
        activeScreen = "team_form"
        teamsView = null; teamDetailView = null; teamMembersView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_form, container, false)
        teamFormView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_form_title).text = if (team == null) "Tạo ban mới" else "Sửa thông tin ban"
        view.findViewById<TextView>(R.id.team_form_back).setOnClickListener { if (team == null) showTeams() else showTeamDetail(team) }
        val nameInput = view.findViewById<EditText>(R.id.team_form_name)
        val descInput = view.findViewById<EditText>(R.id.team_form_description)
        nameInput.setText(team?.name.orEmpty())
        descInput.setText(team?.description.orEmpty())
        view.findViewById<Button>(R.id.save_team).setOnClickListener {
            val name = nameInput.text.toString().trim()
            val description = descInput.text.toString().trim()
            if (name.isBlank()) {
                nameInput.error = "Nhập tên ban"
                return@setOnClickListener
            }
            if (name.length > 120) {
                nameInput.error = "Tên ban tối đa 120 ký tự"
                return@setOnClickListener
            }
            if (description.length > 500) {
                descInput.error = "Mô tả tối đa 500 ký tự"
                return@setOnClickListener
            }
            val id = team?.id
            if (id == null) {
                membersVm.createDepartment(name, description.ifBlank { null })
            } else {
                membersVm.updateDepartment(id, name, description.ifBlank { null })
            }
        }
        renderTeamFormState(view, membersVm.state.value)
    }

    private fun renderTeamFormState(view: View, state: MembersUiState) {
        val btn = view.findViewById<Button>(R.id.save_team)
        btn.isEnabled = !state.saving
        btn.text = if (state.saving) "Đang lưu..." else "Lưu thông tin ban"
    }

    private fun showTeamDetail(team: ClubTeam) {
        activeScreen = "team_detail"
        teamsView = null; teamFormView = null; teamMembersView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_detail, container, false)
        teamDetailView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_detail_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.team_detail_name).text = team.name
        view.findViewById<TextView>(R.id.team_detail_description).text = team.description.ifBlank { "Chưa có mô tả cho ban này." }
        val isOwner = appContainer.session.isOwner
        val editBtn = view.findViewById<Button>(R.id.edit_team)
        editBtn.visibility = if (isOwner && team.id != null) View.VISIBLE else View.GONE
        editBtn.setOnClickListener { showTeamForm(selectedTeam ?: team) }
        view.findViewById<Button>(R.id.assign_member).setOnClickListener { showTeamMembers(selectedTeam ?: team) }
        val deleteBtn = view.findViewById<Button>(R.id.delete_team)
        deleteBtn.visibility = if (isOwner && team.id != null) View.VISIBLE else View.GONE
        deleteBtn.setOnClickListener { confirmDeleteTeam(selectedTeam ?: team) }
        view.findViewById<Button>(R.id.open_team_member_list).setOnClickListener {
            val current = selectedTeam ?: team
            membersVm.setDepartmentFilter(current.id, if (current.id != null) current.name else "Tất cả ban")
            showList()
        }
        team.id?.let { membersVm.loadDepartmentMembers(it) }
        renderTeamDetail(view, team, membersVm.state.value)
    }

    private fun confirmDeleteTeam(team: ClubTeam) {
        val id = team.id ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Xóa ban")
            .setMessage("Bạn có chắc muốn xóa \"${team.name}\"? Chỉ có thể xóa ban không còn thành viên.")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa") { _, _ ->
                membersVm.deleteDepartment(id)
            }
            .show()
    }

    private fun renderTeamDetail(view: View, team: ClubTeam, state: MembersUiState) {
        val latest = team.id?.let { id -> state.departments.firstOrNull { it.id == id } }
        if (latest != null) {
            team.name = latest.name
            team.description = latest.description.orEmpty()
            view.findViewById<TextView>(R.id.team_detail_name).text = latest.name
            view.findViewById<TextView>(R.id.team_detail_description).text =
                latest.description?.takeIf { it.isNotBlank() } ?: "Chưa có mô tả cho ban này."
        }
        view.findViewById<Button>(R.id.delete_team).isEnabled = !state.saving
        renderTeamDetailMembers(view, team, state)
    }

    private fun positionLabel(position: String?) = when (position?.uppercase()) {
        "HEAD", "TRUONG_BAN", "LEADER" -> "Trưởng ban"
        "DEPUTY", "PHO_BAN" -> "Phó ban"
        else -> "Thành viên"
    }

    private fun renderTeamDetailMembers(view: View, team: ClubTeam, state: MembersUiState) {
        val list = view.findViewById<LinearLayout>(R.id.team_detail_members)
        list.removeAllViews()
        val deptId = team.id ?: return
        if (state.departmentMembersLoading && state.departmentMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Đang tải thành viên..."
                setTextColor(getColor(R.color.muted))
                setPadding(4, 16, 4, 16)
            })
            return
        }
        if (state.departmentMembersError != null && state.departmentMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "${state.departmentMembersError.toMessage(this@MainActivity)}\nChạm để thử lại"
                setTextColor(getColor(R.color.danger))
                setPadding(4, 16, 4, 16)
                setOnClickListener { membersVm.loadDepartmentMembers(deptId) }
            })
            return
        }
        if (state.departmentMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Ban chưa có thành viên"
                setTextColor(getColor(R.color.muted))
                setPadding(4, 16, 4, 16)
            })
            return
        }
        state.departmentMembers.forEach { member ->
            val row = layoutInflater.inflate(R.layout.qt_item_team_member, list, false)
            row.findViewById<TextView>(R.id.team_member_name).text = member.fullName
            val studentSuffix = member.studentId?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
            row.findViewById<TextView>(R.id.team_member_role).text =
                "${positionLabel(member.position)}$studentSuffix"
            row.setOnClickListener { chooseTeamRole(team, member) }
            list.addView(row)
        }
    }

    private fun showTeamMembers(team: ClubTeam) {
        val deptId = team.id ?: return
        activeScreen = "team_members"
        teamsView = null; teamDetailView = null; teamFormView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_members, container, false)
        teamMembersView = view
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_members_back).setOnClickListener { showTeamDetail(team) }
        view.findViewById<TextView>(R.id.team_members_title).text = "Thành viên · ${team.name}"
        selectedAssignableUserIds.clear()
        selectedAssignableUserIds.addAll(membersVm.state.value.departmentMembers.map { it.userId })
        view.findViewById<Button>(R.id.save_team_members).setOnClickListener {
            membersVm.syncDepartmentMembers(deptId, selectedAssignableUserIds.toSet())
        }
        renderTeamMembers(view, team, membersVm.state.value)
        membersVm.loadAssignableMembers()
    }

    private fun renderTeamMembers(view: View, team: ClubTeam, state: MembersUiState) {
        val saveBtn = view.findViewById<Button>(R.id.save_team_members)
        saveBtn.isEnabled = !state.saving
        saveBtn.text = if (state.saving) "Đang lưu..." else "Lưu danh sách thành viên"
        val list = view.findViewById<LinearLayout>(R.id.assignable_member_list)
        list.removeAllViews()
        if (state.assignableLoading && state.assignableMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Đang tải danh sách thành viên CLB..."
                setTextColor(getColor(R.color.muted))
                setPadding(4, 24, 4, 24)
            })
            return
        }
        if (state.assignableError != null && state.assignableMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "${state.assignableError.toMessage(this@MainActivity)}\nChạm để thử lại"
                setTextColor(getColor(R.color.danger))
                setPadding(4, 24, 4, 24)
                setOnClickListener { membersVm.loadAssignableMembers() }
            })
            return
        }
        if (state.assignableMembers.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "Chưa có thành viên nào đang hoạt động"
                setTextColor(getColor(R.color.muted))
                setPadding(4, 24, 4, 24)
            })
            return
        }
        val isOwner = appContainer.session.isOwner
        val currentUserId = appContainer.session.user.value?.id
        val currentDeptMemberIds = state.departmentMembers.map { it.userId }.toSet()
        state.assignableMembers.forEach { member ->
            val row = layoutInflater.inflate(R.layout.qt_item_assignable_member, list, false)
            val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
            row.findViewById<TextView>(R.id.assignable_name).text = member.fullName
            row.findViewById<TextView>(R.id.assignable_meta).text = "${member.studentId.orEmpty()} · $deptNames"
            val check = row.findViewById<CheckBox>(R.id.assignable_check)
            val isInDept = currentDeptMemberIds.contains(member.id)
            val lockReason = when {
                !isOwner && isInDept && member.role == "owner" ->
                    "Ban điều hành không có quyền gỡ Chủ nhiệm khỏi ban"
                !isOwner && isInDept && member.id == currentUserId ->
                    "Ban điều hành không thể tự gỡ mình khỏi ban"
                else -> null
            }
            check.setOnCheckedChangeListener(null)
            check.isChecked = selectedAssignableUserIds.contains(member.id)
            check.isEnabled = lockReason == null
            check.setOnCheckedChangeListener { _, checked ->
                if (lockReason != null && !checked) {
                    check.isChecked = true
                    Toast.makeText(this, lockReason, Toast.LENGTH_SHORT).show()
                    return@setOnCheckedChangeListener
                }
                if (checked) selectedAssignableUserIds.add(member.id)
                else selectedAssignableUserIds.remove(member.id)
            }
            row.setOnClickListener {
                if (lockReason != null) {
                    Toast.makeText(this, lockReason, Toast.LENGTH_SHORT).show()
                } else {
                    check.isChecked = !check.isChecked
                }
            }
            list.addView(row)
        }
    }

    private fun chooseTeamRole(team: ClubTeam, member: DepartmentMemberDto) {
        val deptId = team.id ?: return
        val isOwner = appContainer.session.isOwner
        val currentUserId = appContainer.session.user.value?.id
        if (!isOwner && member.role == "owner") {
            Toast.makeText(this, "Ban điều hành không có quyền gỡ Chủ nhiệm khỏi ban", Toast.LENGTH_SHORT).show()
            return
        }
        if (!isOwner && member.userId == currentUserId) {
            Toast.makeText(this, "Ban điều hành không thể tự gỡ mình khỏi ban", Toast.LENGTH_SHORT).show()
            return
        }
        val actions = if (isOwner) {
            listOf(
                "Trưởng ban" to { membersVm.updateDepartmentMemberPosition(deptId, member.userId, "head") },
                "Phó ban" to { membersVm.updateDepartmentMemberPosition(deptId, member.userId, "deputy") },
                "Thành viên" to { membersVm.updateDepartmentMemberPosition(deptId, member.userId, "member") },
                "Gỡ khỏi ban" to { confirmRemoveFromTeam(deptId, team.name, member) },
            )
        } else {
            listOf(
                "Gỡ khỏi ban" to { confirmRemoveFromTeam(deptId, team.name, member) },
            )
        }
        AlertDialog.Builder(this)
            .setTitle("Chức vụ · ${member.fullName}")
            .setItems(actions.map { it.first }.toTypedArray()) { _, which ->
                actions[which].second()
            }
            .show()
    }

    private fun confirmRemoveFromTeam(deptId: Int, teamName: String, member: DepartmentMemberDto) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Gỡ khỏi ban")
            .setMessage("Gỡ ${member.fullName} khỏi $teamName?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Gỡ") { _, _ ->
                membersVm.removeDepartmentMember(deptId, member.userId)
            }
            .show()
    }

    private fun showList() {
        activeScreen = "members"
        teamsView = null; teamDetailView = null; memberDetailView = null; memberFormView = null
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
        screen.findViewById<TextView>(R.id.filter_department).text = "${state.departmentName}⌄"
        screen.findViewById<TextView>(R.id.filter_role).text =
            "${state.role?.let { roleLabel(it) } ?: "Vai trò"}⌄"
        screen.findViewById<TextView>(R.id.filter_status).text =
            "${state.status?.let { statusLabel(it) } ?: "Tất cả"}⌄"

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

        if (state.error != null) {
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
            Triple(R.id.nav_profile, R.id.icon_profile, R.id.label_profile)
        )
        navItems.forEach { (id, iconId, labelId) ->
            findViewById<View>(id).setBackgroundResource(if (id == activeId) R.drawable.nav_selected else android.R.color.transparent)
            val color = getColor(if (id == activeId) R.color.primary else R.color.muted)
            findViewById<ImageView>(iconId).setColorFilter(color)
            findViewById<TextView>(labelId).setTextColor(color)
        }
    }

    private fun showAdminNotifications() {
        removeManagedEvents()
        activeScreen = "notifications"
        teamsView = null; teamDetailView = null; teamMembersView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_notifications)
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_history, container, false)
        container.removeAllViews(); container.addView(view)

        val list = view.findViewById<LinearLayout>(R.id.history_list)
        val search = view.findViewById<EditText>(R.id.history_search)
        view.findViewById<Button>(R.id.history_compose).setOnClickListener { showAdminNotificationCompose() }

        val sentItems = mutableListOf<ClubAnnouncement>()

        fun render() {
            val all = if (sentItems.isNotEmpty()) sentItems else notificationsVm.announcements
            view.findViewById<TextView>(R.id.history_heading).text = getString(R.string.notification_history_heading, all.size)
            list.removeAllViews()
            val q = search.text.toString().trim()
            val matches = all.filter { it.title.contains(q, true) || it.body.contains(q, true) }
            if (matches.isEmpty()) {
                list.addView(TextView(this).apply {
                    text = getString(R.string.notification_empty); textSize = 12f
                    setTextColor(getColor(R.color.muted))
                    gravity = android.view.Gravity.CENTER; setPadding(0, dp(28), 0, dp(28))
                })
                return
            }
            matches.forEach { item ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundResource(R.drawable.notice_tint_bg)
                    setPadding(dp(16), dp(15), dp(16), dp(15))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(12) }
                    isClickable = true; isFocusable = true
                }
                card.addView(TextView(this).apply {
                    text = item.title; textSize = 14f; setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(getColor(R.color.ink))
                })
                card.addView(TextView(this).apply {
                    text = item.body; textSize = 12f; setPadding(0, dp(7), 0, 0)
                    setTextColor(getColor(R.color.muted))
                })
                card.addView(TextView(this).apply {
                    text = getString(R.string.member_meta_format, item.time, item.sender)
                    textSize = 10f; setPadding(0, dp(7), 0, 0)
                    setTextColor(getColor(R.color.primary))
                })
                card.setOnClickListener { showAdminNotificationDetail(item) }
                list.addView(card)
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()

        apiRequest("GET", "/notifications/sent?limit=50") { status, body ->
            if (activeScreen != "notifications") return@apiRequest
            if (status in 200..299) {
                val arr = body.optJSONArray("items")
                sentItems.clear()
                if (arr != null) {
                    val vnZone = java.time.ZoneId.of("Asia/Ho_Chi_Minh")
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val rawTime = obj.optString("created_at", "")
                        val formattedTime = try {
                            val zdt = Instant.parse(rawTime).atZone(vnZone)
                            String.format("%02d:%02d · %02d/%02d/%04d", zdt.hour, zdt.minute, zdt.dayOfMonth, zdt.monthValue, zdt.year)
                        } catch (_: Exception) {
                            rawTime.replace('T', ' ').take(16)
                        }
                        val recipientLabel = obj.optString("recipient_label", "Toàn câu lạc bộ")
                        val recipientCount = obj.optInt("recipient_count", 0)
                        val audience = if (recipientCount > 0) "$recipientLabel · $recipientCount thành viên" else recipientLabel
                        sentItems.add(
                            ClubAnnouncement(
                                title = obj.optString("title", ""),
                                body = obj.optString("body", ""),
                                sender = obj.optString("sender_name", "Ban chủ nhiệm"),
                                time = formattedTime,
                                recipient = audience,
                                pushEnabled = obj.optBoolean("push", true),
                                unread = false,
                            )
                        )
                    }
                }
                render()
            }
        }
    }

    private fun showAdminNotificationDetail(item: ClubAnnouncement) {
        activeScreen = "notification_detail"
        bottomNav.visibility = View.GONE
        screenBack = { showAdminNotifications() }
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_detail, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { showAdminNotifications() }
        view.findViewById<Button>(R.id.detail_history).setOnClickListener { showAdminNotifications() }
        view.findViewById<TextView>(R.id.detail_meta).text = getString(R.string.member_meta_format, item.time, item.sender)
        view.findViewById<TextView>(R.id.detail_title).text = item.title
        view.findViewById<TextView>(R.id.detail_body).text = item.body
        view.findViewById<TextView>(R.id.detail_audience).text = item.recipient
    }

    private fun showAdminNotificationCompose() {
        activeScreen = "notification_compose"
        bottomNav.visibility = View.GONE
        screenBack = { showAdminNotifications() }
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_compose, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.compose_back).setOnClickListener { showAdminNotifications() }

        val titleInput = view.findViewById<EditText>(R.id.compose_title)
        val bodyInput = view.findViewById<EditText>(R.id.compose_body)
        titleInput.setText("")
        bodyInput.setText("")
        bodyInput.hint = "Nhập nội dung thông báo gửi đến thành viên"

        val audienceText = view.findViewById<TextView>(R.id.compose_audience)
        val spinner = view.findViewById<Spinner>(R.id.compose_recipient)
        val sendBtn = view.findViewById<Button>(R.id.compose_send)

        data class RecipientOption(val id: Int?, val label: String, val count: Int?)
        val options = mutableListOf(RecipientOption(null, "Toàn câu lạc bộ", null))
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mutableListOf("Toàn câu lạc bộ"))
        spinner.adapter = adapter

        fun updateAudienceLabel() {
            val opt = options.getOrNull(spinner.selectedItemPosition) ?: return
            audienceText.text = when {
                opt.count != null -> "Sẵn sàng gửi đến ${opt.count} thành viên (${opt.label})"
                else -> "Sẵn sàng gửi đến ${opt.label}"
            }
        }
        updateAudienceLabel()

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) = updateAudienceLabel()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        // Tải danh sách ban và tổng số thành viên thật từ backend
        apiRequest("GET", "/members?page=1&limit=1&status=active") { status, body ->
            if (activeScreen != "notification_compose") return@apiRequest
            if (status in 200..299) {
                val total = body.optJSONObject("pagination")?.optInt("total", 0) ?: 0
                if (total > 0) {
                    options[0] = RecipientOption(null, "Toàn câu lạc bộ", total)
                    updateAudienceLabel()
                }
            }
        }
        apiRequest("GET", "/departments") { status, body ->
            if (activeScreen != "notification_compose") return@apiRequest
            if (status in 200..299) {
                val arr = body.optJSONArray("data") ?: return@apiRequest
                val first = options[0]
                options.clear()
                options.add(first)
                val labels = mutableListOf(first.label)
                for (i in 0 until arr.length()) {
                    val d = arr.getJSONObject(i)
                    val id = d.optInt("id", 0)
                    val name = d.optString("name", "")
                    val count = d.optInt("member_count", 0)
                    if (id > 0 && name.isNotBlank()) {
                        options.add(RecipientOption(id, name, count))
                        labels.add(name)
                    }
                }
                adapter.clear()
                adapter.addAll(labels)
                adapter.notifyDataSetChanged()
                updateAudienceLabel()
            }
        }

        sendBtn.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val body = bodyInput.text.toString().trim()
            if (title.isBlank()) { titleInput.error = "Nhập tiêu đề"; return@setOnClickListener }
            if (body.isBlank()) { bodyInput.error = "Nhập nội dung"; return@setOnClickListener }
            val chosen = options.getOrNull(spinner.selectedItemPosition) ?: options[0]
            val push = true

            sendBtn.isEnabled = false
            sendBtn.text = "Đang gửi..."
            val payload = JSONObject().apply {
                put("title", title)
                put("content", body)
                put("push", push)
                if (chosen.id != null) put("department_id", chosen.id)
            }
            apiRequest("POST", "/notifications", payload) { status, resp ->
                if (activeScreen != "notification_compose") return@apiRequest
                sendBtn.isEnabled = true
                sendBtn.text = "Gửi thông báo"
                if (status in 200..299) {
                    val sentCount = resp.optJSONObject("data")?.optInt("recipient_count", 0) ?: 0
                    val audienceLabel = if (sentCount > 0) "${chosen.label} · $sentCount thành viên" else chosen.label
                    notificationsVm.add(ClubAnnouncement(title, body, appContainer.session.user.value?.fullName ?: "Ban chủ nhiệm", "Vừa xong", audienceLabel, push))
                    if (push) {
                        LocalPushHelper.showPushIfNew(
                            context = this,
                            userId = "admin_${appContainer.session.user.value?.id ?: 0}",
                            notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                            title = title,
                            body = body,
                        )
                    }
                    Toast.makeText(this, "Đã gửi thông báo đến $sentCount thành viên", Toast.LENGTH_SHORT).show()
                    showAdminNotifications()
                } else {
                    val msg = resp.optJSONObject("error")?.optString("message")?.ifBlank { null }
                        ?: "Không thể gửi thông báo (mã $status)"
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showAdminAccount() {
        removeManagedEvents()
        screenBack = null
        activeScreen = "admin_account"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_profile)
        val view = layoutInflater.inflate(R.layout.qt_screen_admin_account, container, false)
        container.removeAllViews(); container.addView(view)

        val bindAdminProfile: () -> Unit = {
            val isOwner = appContainer.session.isOwner
            view.findViewById<TextView>(R.id.admin_screen_title).text =
                if (isOwner) "Tài khoản Chủ nhiệm" else "Tài khoản Ban điều hành"
            view.findViewById<View>(R.id.owner_only_section).visibility =
                if (isOwner) View.VISIBLE else View.GONE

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
        }
        bindAdminProfile()

        lifecycleScope.launch {
            if (appContainer.profileRepository.refreshUser() is ApiResult.Success) {
                if (!appContainer.session.isAdmin) {
                    showRoleRevokedDialog()
                } else if (activeScreen == "admin_account") {
                    bindAdminProfile()
                }
            }
        }

        view.findViewById<View>(R.id.open_locked_account).setOnClickListener { showLockedAccount() }
        view.findViewById<View>(R.id.open_leave_request).setOnClickListener { showLeaveClubAdmin() }
        view.findViewById<View>(R.id.open_chair_transfer).setOnClickListener { showChairTransfer() }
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
    }

    private fun showRoleRevokedDialog() {
        if (roleRevokedDialogShown || isFinishing || isDestroyed) return
        roleRevokedDialogShown = true
        MaterialAlertDialogBuilder(this)
            .setTitle("Quyền truy cập đã thay đổi")
            .setMessage("Vai trò quản trị của bạn đã bị thu hồi. Vui lòng đăng nhập lại.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                appContainer.session.clear()
                NexusActivity.restartToAuth(this)
            }
            .show()
    }

    private fun showLockedAccount(member: MemberDetailDto? = null, fromLeaveFlow: Boolean = false) {
        activeScreen = "locked_account"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_locked_account, container, false)
        container.removeAllViews(); container.addView(view)
        val returnTo = { if (fromLeaveFlow) showLeaveClubAdmin() else showAdminAccount() }
        view.findViewById<TextView>(R.id.locked_account_back).setOnClickListener { returnTo() }
        view.findViewById<Button>(R.id.locked_account_home).setOnClickListener { showAdminAccount() }
        member?.let {
            view.findViewById<TextView>(R.id.locked_member_meta).text = "${it.fullName} · ${it.studentId.orEmpty()}"
            view.findViewById<TextView>(R.id.locked_reason).text = it.statusReason?.takeIf(String::isNotBlank)
                ?: "Tài khoản bị khóa bởi Ban chủ nhiệm."
        }
    }

    /** QT-21: xác nhận khóa độc lập với quyết định duyệt đơn rời CLB. */
    private fun showLockAccountConfirm() {
        activeScreen = "lock_account_confirmation"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_fragment_lock_account, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.tvTitle).text = "Khóa tài khoản"
        view.findViewById<TextView>(R.id.tvSubtitle).text = "UC13 · Xác nhận thao tác"
        view.findViewById<View>(R.id.btnBack).setOnClickListener { showLeaveClubAdmin() }
        selectedLeaveRequest?.let {
            view.findViewById<TextView>(R.id.tvMemberName).text = it.fullName.orEmpty()
            view.findViewById<TextView>(R.id.tvMemberMeta).text =
                "${it.studentId.orEmpty()} · ${it.departmentNames.orEmpty()}"
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener { showLeaveClubAdmin() }
        view.findViewById<View>(R.id.btnConfirm).setOnClickListener { confirm ->
            val reason = view.findViewById<EditText>(R.id.etReason).text.toString().trim()
            val error = view.findViewById<TextView>(R.id.tvReasonError)
            val request = selectedLeaveRequest
            if (reason.length < 5) {
                error.text = "Nhập lý do khóa (ít nhất 5 ký tự)"
                error.visibility = View.VISIBLE
            } else if (request == null) {
                error.text = "Không tìm thấy thành viên cần khóa"
                error.visibility = View.VISIBLE
            } else {
                confirm.isEnabled = false
                lifecycleScope.launch {
                    when (val result = appContainer.membersRepository.updateMemberStatus(
                        request.userId.toInt(), "locked", reason
                    )) {
                        is ApiResult.Success -> {
                            showLockedAccount(result.value, fromLeaveFlow = true)
                            Toast.makeText(this@MainActivity, "Đã khóa đăng nhập · đơn xin rời vẫn được giữ", Toast.LENGTH_LONG).show()
                        }
                        is ApiResult.Failure -> {
                            confirm.isEnabled = true
                            error.text = result.error.toMessage(this@MainActivity)
                            error.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    /** QT-19: dữ liệu mẫu cho yêu cầu rời CLB và thao tác khóa tài khoản. */
    private fun showLeaveClubAdmin() {
        activeScreen = "leave_club_admin"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_leave_club_admin, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.leave_admin_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.leave_admin_approve).setOnClickListener {
            selectedLeaveRequest?.let { showLeaveApproval(it) }
        }
        view.findViewById<Button>(R.id.leave_admin_lock).setOnClickListener {
            if (selectedLeaveRequest != null) showLockAccountConfirm()
        }
        val memberCard = view.findViewById<View>(R.id.leave_admin_member_card)
        val requestCard = view.findViewById<View>(R.id.leave_admin_request_card)
        val approve = view.findViewById<Button>(R.id.leave_admin_approve)
        val warning = view.findViewById<View>(R.id.leave_admin_warning)
        val lock = view.findViewById<Button>(R.id.leave_admin_lock)
        val empty = view.findViewById<TextView>(R.id.leave_admin_empty)
        listOf(memberCard, requestCard, warning).forEach { it.visibility = View.GONE }
        approve.visibility = View.GONE
        lock.visibility = View.GONE
        empty.text = "Đang tải đơn xin rời CLB..."
        empty.visibility = View.VISIBLE
        lifecycleScope.launch {
            when (val result = appContainer.leaveRequestsRepository.pending()) {
                is ApiResult.Success -> {
                    selectedLeaveRequest = result.value.firstOrNull()
                    val request = selectedLeaveRequest
                    if (request == null) {
                        empty.text = "Chưa có đơn xin rời CLB đang chờ duyệt."
                    } else {
                        empty.visibility = View.GONE
                        memberCard.visibility = View.VISIBLE
                        requestCard.visibility = View.VISIBLE
                        warning.visibility = View.VISIBLE
                        approve.visibility = View.VISIBLE
                        lock.visibility = View.VISIBLE
                        view.findViewById<TextView>(R.id.leave_admin_member_name).text = request.fullName.orEmpty()
                        view.findViewById<TextView>(R.id.leave_admin_member_meta).text =
                            "${request.studentId.orEmpty()} · ${request.departmentNames.orEmpty()}"
                        view.findViewById<TextView>(R.id.leave_admin_status).text =
                            (if (request.memberStatus == "locked") "Tài khoản đã khóa" else "Đang hoạt động") +
                                " · Đơn xin rời CLB đang chờ"
                        view.findViewById<TextView>(R.id.leave_admin_reason).text = request.reason
                        lock.isEnabled = request.memberStatus != "locked"
                    }
                }
                is ApiResult.Failure -> {
                    selectedLeaveRequest = null
                    empty.text = result.error.toMessage(this@MainActivity)
                    Toast.makeText(this@MainActivity, empty.text, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showLeaveComplete(request: LeaveRequestDto? = selectedLeaveRequest) {
        activeScreen = "leave_club_complete"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.tv_screen_leave_club_complete, container, false)
        container.removeAllViews(); container.addView(view)
        request?.let {
            view.findViewById<TextView>(R.id.leave_complete_member_name).text = it.fullName.orEmpty()
            view.findViewById<TextView>(R.id.leave_complete_member_meta).text =
                "${it.studentId.orEmpty()} · ${it.departmentNames.orEmpty()}"
        }
        view.findViewById<TextView>(R.id.leave_complete_back).setOnClickListener { showLeaveClubAdmin() }
        view.findViewById<Button>(R.id.leave_complete_profile).setOnClickListener { showLeaveClubAdmin() }
    }

    private fun showLeaveApproval(request: LeaveRequestDto) {
        activeScreen = "leave_club_approval"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_leave_club_approval, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.leave_approval_member_name).text = request.fullName.orEmpty()
        view.findViewById<TextView>(R.id.leave_approval_member_meta).text =
            "${request.studentId.orEmpty()} · ${request.departmentNames.orEmpty()}"
        view.findViewById<TextView>(R.id.leave_approval_reason).text = request.reason
        view.findViewById<View>(R.id.leave_approval_back).setOnClickListener { showLeaveClubAdmin() }
        view.findViewById<TextView>(R.id.cancel_leave_club_approval).setOnClickListener { showLeaveClubAdmin() }
        view.findViewById<TextView>(R.id.approve_leave_club).setOnClickListener { confirm ->
            confirm.isEnabled = false
            lifecycleScope.launch {
                when (val result = appContainer.leaveRequestsRepository.approve(request.id)) {
                    is ApiResult.Success -> {
                        selectedLeaveRequest = result.value
                        showLeaveComplete(result.value)
                        Toast.makeText(this@MainActivity, "Đã duyệt đơn · lịch sử thành viên được giữ lại", Toast.LENGTH_LONG).show()
                    }
                    is ApiResult.Failure -> {
                        confirm.isEnabled = true
                        Toast.makeText(this@MainActivity, result.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun showChairTransfer() {
        activeScreen = "chair_transfer"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.chair_transfer_back).setOnClickListener { showAdminAccount() }
        val radioGroup = view.findViewById<RadioGroup>(R.id.chair_transfer_candidates)
        val continueButton = view.findViewById<Button>(R.id.chair_transfer_continue)
        radioGroup.removeAllViews()
        selectedTransferCandidate = null
        continueButton.isEnabled = false
        lifecycleScope.launch {
            when (val result = appContainer.membersRepository.listMembers(page = 1, limit = 100, status = "active")) {
                is ApiResult.Success -> {
                    val currentId = appContainer.session.user.value?.id
                    transferCandidates = result.value.data.filter {
                        it.id != currentId && it.status == "active" && it.role != "owner"
                    }
                    radioGroup.removeAllViews()
                    transferCandidates.forEach { member ->
                        val option = RadioButton(this@MainActivity).apply {
                            id = View.generateViewId()
                            text = "${member.fullName}\n${member.studentId.orEmpty()} · ${roleLabel(member.role)}"
                            textSize = 14f
                            setPadding(24, 24, 24, 24)
                            buttonTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(7, 134, 163))
                            setBackgroundResource(R.drawable.card_bg)
                            layoutParams = RadioGroup.LayoutParams(
                                RadioGroup.LayoutParams.MATCH_PARENT,
                                RadioGroup.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = 12 }
                            tag = member.id
                        }
                        radioGroup.addView(option)
                    }
                    radioGroup.setOnCheckedChangeListener { group, checkedId ->
                        val checked = group.findViewById<RadioButton>(checkedId)
                        val id = checked?.tag as? Int
                        selectedTransferCandidate = transferCandidates.firstOrNull { it.id == id }
                        continueButton.isEnabled = selectedTransferCandidate != null
                    }
                    if (transferCandidates.isNotEmpty()) radioGroup.check(radioGroup.getChildAt(0).id)
                    else Toast.makeText(this@MainActivity, "Không có thành viên đang hoạt động đủ điều kiện", Toast.LENGTH_LONG).show()
                }
                is ApiResult.Failure -> Toast.makeText(this@MainActivity, result.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
            }
        }
        continueButton.setOnClickListener { if (selectedTransferCandidate != null) showTransferConfirmation() }
    }

    private fun showTransferConfirmation() {
        activeScreen = "transfer_confirmation"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_confirmation, container, false)
        container.removeAllViews(); container.addView(view)
        val candidate = selectedTransferCandidate ?: run { showChairTransfer(); return }
        val root = (view as android.view.ViewGroup).getChildAt(0) as android.view.ViewGroup
        val ownerCard = root.getChildAt(2) as android.view.ViewGroup
        (ownerCard.getChildAt(1) as TextView).text = candidate.fullName
        (ownerCard.getChildAt(2) as TextView).text = "${candidate.studentId.orEmpty()} · ${roleLabel(candidate.role)}"
        view.findViewById<TextView>(R.id.transfer_confirmation_back).setOnClickListener { showChairTransfer() }
        view.findViewById<TextView>(R.id.transfer_back_to_selection).setOnClickListener { showChairTransfer() }
        view.findViewById<Button>(R.id.confirm_chair_transfer).setOnClickListener {
            val password = view.findViewById<EditText>(R.id.transfer_current_password)
            if (password.text.isNullOrBlank()) {
                password.error = "Nhập mật khẩu hiện tại để xác nhận"
                password.requestFocus()
            } else {
                val confirmButton = view.findViewById<Button>(R.id.confirm_chair_transfer)
                MaterialAlertDialogBuilder(this)
                    .setTitle("Xác nhận chuyển giao Chủ nhiệm")
                    .setMessage(
                        "Bạn có chắc chắn muốn chuyển quyền Chủ nhiệm cho ${candidate.fullName} không? " +
                            "Sau khi xác nhận, tài khoản của bạn sẽ chuyển về vai trò Ban điều hành và phiên hiện tại sẽ kết thúc."
                    )
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton("Chuyển giao") { _, _ ->
                        confirmButton.isEnabled = false
                        lifecycleScope.launch {
                            when (val result = appContainer.membersRepository.transferOwnership(candidate.id, password.text.toString())) {
                                is ApiResult.Success -> showTransferSuccess(result.value.newOwner.fullName)
                                is ApiResult.Failure -> {
                                    confirmButton.isEnabled = true
                                    Toast.makeText(this@MainActivity, result.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                    .show()
            }
        }
    }

    private fun showTransferSuccess(newOwnerName: String) {
        activeScreen = "transfer_success"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_success, container, false)
        container.removeAllViews(); container.addView(view)
        val root = (view as android.view.ViewGroup).getChildAt(0) as android.view.ViewGroup
        val ownerCard = root.getChildAt(3) as android.view.ViewGroup
        (ownerCard.getChildAt(1) as TextView).text = newOwnerName
        view.findViewById<TextView>(R.id.transfer_success_continue).setOnClickListener { endTransferredSession() }
    }

    private fun endTransferredSession() {
        lifecycleScope.launch {
            appContainer.authRepository.logout()
            NexusActivity.restartToAuth(this@MainActivity)
        }
    }

    private fun showRolePermission(member: MemberDetailDto) {
        activeScreen = "role_permission"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
        rolePermissionMember = member
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_role_permission, container, false)
        rolePermissionView = view
        container.removeAllViews(); container.addView(view)

        val isViewerOwner = appContainer.session.isOwner
        val isTargetOwner = member.role == "owner"
        val isDeptHead = member.departments.orEmpty().any {
            it.position.equals("head", ignoreCase = true) || it.position.equals("TRUONG_BAN", ignoreCase = true)
        }
        val deptNames = member.departments.orEmpty().joinToString(", ") { it.name }.ifBlank { "Chưa phân ban" }
        val primaryDept = member.departments.orEmpty().firstOrNull()?.name ?: "Chưa phân ban"
        val studentIdPart = member.studentId?.takeIf { it.isNotBlank() }
        val memberMeta = listOfNotNull(studentIdPart, deptNames).joinToString(" · ")

        view.findViewById<View>(R.id.role_permission_back).setOnClickListener { showDetail(member.id) }
        view.findViewById<TextView>(R.id.role_permission_subtitle).text = "$primaryDept / ${member.fullName}"
        view.findViewById<TextView>(R.id.role_permission_member_name).text = member.fullName
        view.findViewById<TextView>(R.id.role_permission_member).text = memberMeta

        val cardMember = view.findViewById<View>(R.id.role_card_member)
        val cardLead = view.findViewById<View>(R.id.role_card_lead)
        val cardBoard = view.findViewById<View>(R.id.role_card_board)
        val radioMember = view.findViewById<View>(R.id.role_radio_member)
        val radioLead = view.findViewById<View>(R.id.role_radio_lead)
        val radioBoard = view.findViewById<View>(R.id.role_radio_board)
        val noticeTitle = view.findViewById<TextView>(R.id.role_permission_notice_title)
        val notice = view.findViewById<TextView>(R.id.role_permission_notice)
        val saveBtn = view.findViewById<Button>(R.id.save_system_role)
        val transferBtn = view.findViewById<Button>(R.id.open_chair_transfer_from_role)

        var selectedRoleKey: String? = when {
            member.role == "exec" && isDeptHead -> "lead"
            member.role == "exec" -> "board"
            member.role == "member" -> "member"
            else -> null
        }

        fun updateRoleSelectionUi() {
            val isMember = selectedRoleKey == "member"
            val isLead = selectedRoleKey == "lead"
            val isBoard = selectedRoleKey == "board"

            radioMember.setBackgroundResource(if (isMember) R.drawable.bg_radio_checked else R.drawable.bg_radio_unchecked)
            radioLead.setBackgroundResource(if (isLead) R.drawable.bg_radio_checked else R.drawable.bg_radio_unchecked)
            radioBoard.setBackgroundResource(if (isBoard) R.drawable.bg_radio_checked else R.drawable.bg_radio_unchecked)

            cardMember.setBackgroundResource(if (isMember) R.drawable.bg_role_card_selected else R.drawable.bg_role_card_unselected)
            cardLead.setBackgroundResource(if (isLead) R.drawable.bg_role_card_selected else R.drawable.bg_role_card_unselected)
            cardBoard.setBackgroundResource(if (isBoard) R.drawable.bg_role_card_selected else R.drawable.bg_role_card_unselected)
        }
        updateRoleSelectionUi()

        val editable = isViewerOwner && !isTargetOwner
        val cardAlpha = if (editable) 1f else 0.6f
        listOf(cardMember, cardLead, cardBoard).forEach { card ->
            card.isEnabled = editable
            card.alpha = cardAlpha
        }
        if (editable) {
            cardMember.setOnClickListener { selectedRoleKey = "member"; updateRoleSelectionUi() }
            cardLead.setOnClickListener { selectedRoleKey = "lead"; updateRoleSelectionUi() }
            cardBoard.setOnClickListener { selectedRoleKey = "board"; updateRoleSelectionUi() }
        }
        saveBtn.isEnabled = editable
        saveBtn.alpha = if (editable) 1f else 0.5f

        when {
            !isViewerOwner -> {
                noticeTitle.text = "Chỉ chủ nhiệm được thay đổi vai trò."
                notice.text = "Bạn chỉ có quyền xem vai trò hiện tại của thành viên."
            }
            isTargetOwner -> {
                noticeTitle.text = "Không thể đổi trực tiếp vai trò Chủ nhiệm."
                notice.text = "Vai trò Chủ nhiệm chỉ có thể thay đổi qua chức năng Chuyển giao Chủ nhiệm."
                transferBtn.visibility = View.VISIBLE
                transferBtn.setOnClickListener { showChairTransfer() }
            }
            else -> {
                noticeTitle.text = "Chỉ chủ nhiệm được thay đổi vai trò."
                notice.text = "Quyền được áp dụng theo vai trò đã chọn; không thay đổi ban của thành viên."
            }
        }

        saveBtn.setOnClickListener {
            if (!editable) return@setOnClickListener
            when (selectedRoleKey) {
                "member" -> {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Xác nhận phân quyền")
                        .setMessage("Đổi vai trò hệ thống của ${member.fullName} sang Thành viên? Thay đổi sẽ có hiệu lực ngay lập tức.")
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton("Xác nhận") { _, _ ->
                            membersVm.updateMemberRole(member.id, "member")
                        }
                        .show()
                }
                "board" -> {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Xác nhận phân quyền")
                        .setMessage("Cấp vai trò Ban điều hành cho ${member.fullName}? Thành viên sẽ có quyền quản trị ngay lập tức.")
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton("Xác nhận") { _, _ ->
                            membersVm.updateMemberRole(member.id, "exec")
                        }
                        .show()
                }
                "lead" -> {
                    val depts = member.departments.orEmpty()
                    if (depts.isEmpty()) {
                        Toast.makeText(
                            this,
                            "Thành viên chưa thuộc ban nào. Vui lòng thêm vào ban trước khi gán Trưởng ban.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@setOnClickListener
                    }
                    val confirmHead: (Int, String) -> Unit = { deptId, deptName ->
                        val note = if (member.role != "exec") {
                            " Thành viên cũng sẽ được cấp quyền quản trị để điều phối đội ngũ trong ban."
                        } else ""
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Xác nhận gán Trưởng ban")
                            .setMessage("Gán ${member.fullName} làm Trưởng ban $deptName?$note")
                            .setNegativeButton(R.string.cancel, null)
                            .setPositiveButton("Xác nhận") { _, _ ->
                                membersVm.assignDepartmentHeadRole(
                                    memberId = member.id,
                                    departmentId = deptId,
                                    departmentName = deptName,
                                    promoteToExec = member.role != "exec",
                                )
                            }
                            .show()
                    }
                    if (depts.size == 1) {
                        confirmHead(depts[0].id, depts[0].name)
                    } else {
                        chooseFilter("Chọn ban để gán Trưởng ban", depts.map { it.name }) { idx ->
                            confirmHead(depts[idx].id, depts[idx].name)
                        }
                    }
                }
                else -> {
                    Toast.makeText(this, "Vui lòng chọn vai trò", Toast.LENGTH_SHORT).show()
                }
            }
        }
        renderRolePermissionState(view, membersVm.state.value)
    }

    private fun renderRolePermissionState(view: View, state: MembersUiState) {
        val member = rolePermissionMember ?: return
        val editable = appContainer.session.isOwner && member.role != "owner"
        val saveBtn = view.findViewById<Button>(R.id.save_system_role)
        saveBtn.isEnabled = editable && !state.saving
        saveBtn.text = if (state.saving) "Đang lưu..." else "Lưu phân quyền"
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
        teamsView = null; memberListView = null; memberFormView = null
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
        val statusColor = when (member.status) {
            "active" -> getColor(R.color.primary)
            "pending" -> 0xFFD97706.toInt()
            else -> getColor(R.color.danger)
        }
        view.findViewById<TextView>(R.id.detail_status).apply {
            text = statusLabel(member.status)
            setTextColor(statusColor)
        }
        val openStatusPicker: (View) -> Unit = {
            val labels = listOf("Hoạt động", "Chờ duyệt", "Đã rời", "Bị khóa")
            val values = listOf("active", "pending", "left", "locked")
            chooseFilter("Đổi trạng thái thành viên", labels) { idx ->
                val nextStatus = values[idx]
                if (nextStatus != member.status) {
                    membersVm.updateMemberStatus(member.id, nextStatus)
                }
            }
        }
        view.findViewById<View>(R.id.detail_status_row).setOnClickListener(openStatusPicker)
        view.findViewById<View>(R.id.btn_change_status).setOnClickListener(openStatusPicker)
        view.findViewById<TextView>(R.id.detail_registered).text = "Đã đăng ký\n$registered sự kiện"
        view.findViewById<TextView>(R.id.detail_attended).text = "Đã tham gia\n$attended sự kiện"
        view.findViewById<Button>(R.id.open_member_permissions).setOnClickListener { showRolePermission(member) }
    }

    private fun showForm(member: MemberDetailDto?) {
        activeScreen = "form"
        teamsView = null; memberListView = null; memberDetailView = null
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

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        val attendanceBack = screenBack
        if (attendanceBack != null) {
            screenBack = null
            attendanceBack()
            return
        }
        if (bottomNav.visibility == View.GONE) {
            when (activeScreen) {
                "form" -> editingMemberId?.let { showDetail(it) } ?: showList()
                "role_permission" -> rolePermissionMember?.let { showDetail(it.id) } ?: showList()
                "detail" -> showList()
                "team_detail", "team_form", "team_members" -> showTeams()
                "locked_account", "chair_transfer", "transfer_confirmation" -> showAdminAccount()
                "transfer_success" -> endTransferredSession()
                "leave_club_admin", "leave_club_approval", "leave_club_complete", "lock_account_confirmation" -> showLeaveClubAdmin()
                else -> showList()
            }
        } else super.onBackPressed()
    }
    private fun showAttendanceEventDetail() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = { showTeams() }
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_events)
        val view = layoutInflater.inflate(R.layout.qt_screen_event_detail_attendance, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.event_detail_back).setOnClickListener { showTeams() }
        view.findViewById<TextView>(R.id.open_attendance_qr).setOnClickListener { showAttendanceQr() }
        view.findViewById<TextView>(R.id.open_attendance_list).setOnClickListener { showAttendanceList() }
        view.findViewById<TextView>(R.id.open_event_management).setOnClickListener { showManagedEvents() }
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

    private fun showAdminOverview() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = null
        activeScreen = "overview"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_admin_overview, container, false)
        container.removeAllViews(); container.addView(view)

        val now = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
        val month = now.monthValue
        val year = now.year
        val timeText = String.format("%02d:%02d", now.hour, now.minute)
        view.findViewById<TextView>(R.id.overview_subtitle).text = "Ban chủ nhiệm · Tháng $month, $year"
        view.findViewById<TextView>(R.id.overview_hero_badge).text = "BLOW NEXUS  /  THÁNG $month"
        view.findViewById<TextView>(R.id.overview_updated_at).text = "Dữ liệu cập nhật lúc $timeText hôm nay"

        view.findViewById<View>(R.id.overview_notifications_bell).setOnClickListener { showAdminNotifications() }
        view.findViewById<View>(R.id.overview_kpi_members).setOnClickListener { showList() }
        view.findViewById<View>(R.id.overview_kpi_upcoming).setOnClickListener { showManagedEvents() }
        view.findViewById<View>(R.id.overview_kpi_attendance).setOnClickListener { showAttendanceStatistics() }
        view.findViewById<View>(R.id.overview_create_event).setOnClickListener { showManagedEvents() }
        view.findViewById<View>(R.id.overview_manage_teams).setOnClickListener { showTeams() }
        view.findViewById<View>(R.id.overview_compose_notice).setOnClickListener { showAdminNotifications() }
        view.findViewById<View>(R.id.overview_activity_stats).setOnClickListener { showAttendanceStatistics() }
        view.findViewById<View>(R.id.overview_all_events).setOnClickListener { showManagedEvents() }
        view.findViewById<View>(R.id.overview_upcoming_card).setOnClickListener { showManagedEvents() }

        val memberCountView = view.findViewById<TextView>(R.id.overview_member_count)
        val upcomingCountView = view.findViewById<TextView>(R.id.overview_upcoming_count)
        val attendanceRateView = view.findViewById<TextView>(R.id.overview_attendance_rate)

        val cachedTotal = membersVm.state.value.pagination.total
        if (cachedTotal > 0) memberCountView.text = cachedTotal.toString()

        apiRequest("GET", "/members?page=1&limit=1&status=active") { status, body ->
            if (activeScreen != "overview") return@apiRequest
            if (status in 200..299) {
                val total = body.optJSONObject("pagination")?.optInt("total", 0) ?: 0
                memberCountView.text = total.toString()
            }
        }

        apiRequest("GET", "/events?status=upcoming&page=1&limit=5") { status, body ->
            if (activeScreen != "overview") return@apiRequest
            if (status in 200..299) {
                val arr = body.optJSONArray("items") ?: body.optJSONArray("data")
                val total = when {
                    body.has("total") -> body.optInt("total", arr?.length() ?: 0)
                    body.optJSONObject("pagination") != null -> body.optJSONObject("pagination")?.optInt("total", arr?.length() ?: 0) ?: 0
                    else -> arr?.length() ?: 0
                }
                upcomingCountView.text = String.format("%02d", total)
                if (arr != null && arr.length() > 0) {
                    val ev = arr.getJSONObject(0)
                    val title = ev.optString("name").ifBlank { ev.optString("title", "Sự kiện CLB") }
                    val location = ev.optString("location", "")
                    val capacity = ev.optInt("capacity", 0)
                    val registered = ev.optInt("registered_count", 0)
                    val remaining = if (ev.has("available_slots")) ev.optInt("available_slots", 0) else (capacity - registered).coerceAtLeast(0)
                    val startRaw = ev.optString("start_at").ifBlank { ev.optString("start_time", "") }
                    val endRaw = ev.optString("end_at").ifBlank { ev.optString("end_time", "") }
                    val vnZone = java.time.ZoneId.of("Asia/Ho_Chi_Minh")
                    val startZdt = try { Instant.parse(startRaw).atZone(vnZone) } catch (_: Exception) { null }
                    val endZdt = try { Instant.parse(endRaw).atZone(vnZone) } catch (_: Exception) { null }

                    view.findViewById<TextView>(R.id.overview_event_day).text =
                        startZdt?.let { String.format("%02d", it.dayOfMonth) } ?: "—"
                    view.findViewById<TextView>(R.id.overview_event_month).text =
                        startZdt?.let { "THÁNG ${it.monthValue}" } ?: "THÁNG"
                    view.findViewById<TextView>(R.id.overview_event_title).text = title
                    val timeRange = if (startZdt != null && endZdt != null) {
                        String.format("%02d:%02d – %02d:%02d", startZdt.hour, startZdt.minute, endZdt.hour, endZdt.minute)
                    } else ""
                    view.findViewById<TextView>(R.id.overview_event_meta).text =
                        listOf(timeRange, location).filter { it.isNotBlank() }.joinToString(" · ")
                    view.findViewById<TextView>(R.id.overview_event_capacity).text =
                        if (capacity > 0) "$registered/$capacity đã đăng ký · Còn $remaining chỗ" else "$registered đã đăng ký"
                }
            }
        }

        apiRequest("GET", "/stats/events?page=1&limit=100") { status, body ->
            if (activeScreen != "overview") return@apiRequest
            if (status in 200..299) {
                val rows = body.optJSONArray("data")
                var reg = 0
                var att = 0
                if (rows != null) {
                    for (i in 0 until rows.length()) {
                        val r = rows.getJSONObject(i)
                        reg += r.optInt("registered", 0)
                        att += r.optInt("attended", 0)
                    }
                }
                val rate = if (reg > 0) att * 100 / reg else 0
                attendanceRateView.text = "$rate%"
            }
        }
    }

    private fun showAttendanceStatistics() {
        removeManagedEvents()
        qrCountdown?.cancel()
        screenBack = { showAdminOverview() }
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_attendance_statistics, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.statistics_back).setOnClickListener { showAdminOverview() }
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

    companion object {
        private const val MANAGED_EVENTS_TAG = "managed_events"
    }

    override fun onDestroy() {
        qrCountdown?.cancel()
        super.onDestroy()
    }

}
