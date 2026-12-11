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
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import com.example.blow_nexus.ui.notifications.ClubAnnouncement
import com.example.blow_nexus.ui.notifications.NotificationsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import androidx.core.view.isGone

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

private data class ClubNotice(val title: String, val body: String, val sender: String, val time: String, val recipient: String, val unread: Boolean = true, val push: Boolean = true)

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

    private val fallbackTeams = mutableListOf(
        ClubTeam(null, "Ban Truyền thông", "Trưởng ban: Nguyễn Minh Thư", mutableListOf("Trần Huỳnh Long", "Phạm Đăng Hoàng Thiên"), 48, "Nguyễn Minh Thư"),
        ClubTeam(null, "Ban Kỹ thuật", "Trưởng ban: Phạm Đăng Hoàng Thiên", mutableListOf("Phạm Đăng Hoàng Thiên", "Trần Thành Đạt"), 36, "Phạm Đăng Hoàng Thiên"),
        ClubTeam(null, "Ban Hậu cần", "Trưởng ban: Lê Hoàng Nam", mutableListOf("Hồ Ngọc Vân Anh"), 16, "Lê Hoàng Nam"),
        ClubTeam(null, "Ban Sự kiện", "Trưởng ban: Trần Nguyễn Phương Vy", mutableListOf("Trần Nguyễn Phương Vy"), 28, "Trần Nguyễn Phương Vy")
    )
    private lateinit var container: FrameLayout
    private lateinit var bottomNav: View
    private var selectedTeam: ClubTeam? = null
    private var editing = false
    private var query = ""
    private var departmentFilter = "Tất cả ban"
    private var roleFilter = "Tất cả vai trò"
    private var statusFilter = "active"
    private var departmentChip = "Tất cả ban"
    private var roleChip = "Vai trò"
    private var statusChip = "Hoạt động"
    private var leaveApproved = false
    private var leaveAccountLocked = false
    private var noticeFilterUnread = false
    private var selectedNotice: ClubNotice? = null
    private val clubNotices = mutableListOf(
        ClubNotice("Đăng ký ban tổ chức workshop", "Cùng chuẩn bị cho workshop ngày 21/11. Đăng ký trước 18/11 nhé!", "Ban chủ nhiệm", "2 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Cập nhật địa điểm họp CLB", "Buổi họp ngày 25/11 sẽ diễn ra tại phòng B.204. Các bạn nhớ theo dõi lịch nhé!", "Ban sự kiện", "4 giờ trước", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Lịch họp CLB tháng 11", "Hẹn bạn lúc 18:00 ngày 25/11 tại phòng B.204.", "Ban sự kiện", "Hôm nay", "Toàn câu lạc bộ · 128 thành viên"),
        ClubNotice("Chào mừng thành viên mới", "Cảm ơn bạn đã trở thành một phần của Blow Nexus.", "Ban chủ nhiệm", "12/11/2026", "Toàn câu lạc bộ · 128 thành viên", unread = false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Chặn thành viên thường hoặc tài khoản chưa duyệt (pending) truy cập giao diện quản trị.
        if (!appContainer.session.isLoggedIn || !appContainer.session.isAdmin) {
            Toast.makeText(this, R.string.error_not_admin, Toast.LENGTH_LONG).show()
            NexusActivity.restartToAuth(this)
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        container = findViewById(R.id.screen_container)
        bottomNav = findViewById(R.id.bottom_navigation)
        findViewById<View>(R.id.nav_overview).setOnClickListener { showOverview() }
        findViewById<View>(R.id.nav_teams).setOnClickListener { showTeams() }
        findViewById<View>(R.id.nav_events).setOnClickListener { showAttendanceEventDetail() }
        findViewById<View>(R.id.nav_notifications).setOnClickListener { showNoticeHistory() }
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
                    is MembersEvent.Error -> {
                        Toast.makeText(this@MainActivity, event.error.toMessage(this@MainActivity), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        onBackPressedDispatcher.addCallback(this) {
            if (bottomNav.isGone) {
                screenBack?.invoke() ?: when (activeScreen) {
                    "form" -> editingMemberId?.let { showDetail(it) } ?: showList()
                    "detail" -> showList()
                    "team_detail", "team_form", "team_members" -> showTeams()
                    "locked_account", "chair_transfer", "transfer_confirmation" -> showAdminAccount()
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

    private fun showOverview() {
        screenBack = null
        activeScreen = "overview"
        teamsView = null; teamDetailView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_overview)
        val view = layoutInflater.inflate(R.layout.qt_screen_admin_overview, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<View>(R.id.overview_manage_teams).setOnClickListener { showTeams() }
        view.findViewById<View>(R.id.overview_compose_notice).setOnClickListener { showNoticeCompose() }
        view.findViewById<View>(R.id.overview_all_events).setOnClickListener { showTeams() }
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
        screenBack = null
        activeScreen = "teams"
        memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_teams)
        val view = layoutInflater.inflate(R.layout.qt_screen_teams, container, false)
        teamsView = view
        container.removeAllViews(); container.addView(view)
        val addTeam = view.findViewById<TextView>(R.id.add_team)
        addTeam.setOnClickListener { showTeamForm(null) }
        view.findViewById<TextView>(R.id.team_count).text = getString(R.string.team_count_format)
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
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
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
            if (team == null) fallbackTeams.add(ClubTeam(null, "Ban $name", description, mutableListOf(), 0, "Chưa có Trưởng ban")) else { team.name = "Ban $name"; team.description = description }
            Toast.makeText(this, if (team == null) "Đã tạo ban" else "Đã cập nhật ban", Toast.LENGTH_SHORT).show()
            showTeams()
        }
    }

    private fun showTeamDetail(team: ClubTeam) {
        activeScreen = "team_detail"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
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
        if (team.members.isEmpty()) list.addView(TextView(this).apply { text = getString(R.string.empty_team_members); setTextColor(getColor(R.color.muted)); setPadding(4, 16, 4, 16) })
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
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_team_members, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.team_members_back).setOnClickListener { showTeamDetail(team) }
        view.findViewById<TextView>(R.id.team_members_title).text = getString(R.string.team_members_title_format, team.name)
        val list = view.findViewById<LinearLayout>(R.id.assignable_member_list)
        membersVm.state.value.items.forEach { member ->
            val row = layoutInflater.inflate(R.layout.qt_item_assignable_member, list, false)
            row.findViewById<TextView>(R.id.assignable_name).text = member.name
            row.findViewById<TextView>(R.id.assignable_meta).text = getString(R.string.member_meta_format, member.studentId, member.department)
            val check = row.findViewById<CheckBox>(R.id.assignable_check)
            check.isChecked = team.members.contains(member.fullName)
            check.setOnCheckedChangeListener { _, checked ->
                if (checked && !team.members.contains(member.fullName)) { team.members.add(member.fullName); team.roles[member.fullName] = "Thành viên" }
                if (!checked) team.members.remove(member.fullName)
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
        view.findViewById<TextView>(R.id.member_count).text = getString(R.string.member_count)
        view.findViewById<TextView>(R.id.member_section_title).text = "Danh sách thành viên"
        view.findViewById<TextView>(R.id.filter_department).apply {
            text = getString(R.string.dropdown_label_format, departmentChip)
            setOnClickListener { chooseFilter("Ban", listOf("Tất cả ban", "Truyền thông", "Kỹ thuật", "Hậu cần", "Sự kiện")) { value -> departmentFilter = value; departmentChip = if (value == "Tất cả ban") value else value; showList() } }
        }
        view.findViewById<TextView>(R.id.filter_role).apply {
            text = getString(R.string.dropdown_label_format, roleChip)
            setOnClickListener { chooseFilter("Vai trò", listOf("Tất cả vai trò", "Thành viên", "Trưởng ban", "Ban điều hành")) { value -> roleFilter = value; roleChip = if (value == "Tất cả vai trò") "Vai trò" else value; showList() } }
        }
        view.findViewById<TextView>(R.id.filter_status).apply {
            text = getString(R.string.dropdown_label_format, statusChip)
            setOnClickListener { chooseFilter("Trạng thái", listOf("active", "pending", "left", "locked")) { value -> statusFilter = value; statusChip = statusLabel(value); showList() } }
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
            Triple(R.id.nav_profile, R.id.icon_profile, R.id.label_profile)
        )
        navItems.forEach { (id, iconId, labelId) ->
            findViewById<View>(id).setBackgroundResource(if (id == activeId) R.drawable.nav_selected else android.R.color.transparent)
            val color = getColor(if (id == activeId) R.color.primary else R.color.muted)
            findViewById<ImageView>(iconId).setColorFilter(color)
            findViewById<TextView>(labelId).setTextColor(color)
        }
    }

    private fun showMemberNotices() {
        screenBack = null
        activeScreen = "notifications"
        teamsView = null; teamDetailView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_notifications)
        val view = layoutInflater.inflate(R.layout.tv_screen_notifications, container, false)
        container.removeAllViews(); container.addView(view)
        val all = view.findViewById<Button>(R.id.filter_all)
        val unread = view.findViewById<Button>(R.id.filter_unread)
        val list = view.findViewById<LinearLayout>(R.id.notice_list)
        fun render() {
            all.backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(if (!noticeFilterUnread) R.color.primary else R.color.chip_bg))
            all.setTextColor(getColor(if (!noticeFilterUnread) R.color.white else R.color.primary))
            unread.backgroundTintList = android.content.res.ColorStateList.valueOf(getColor(if (noticeFilterUnread) R.color.primary else R.color.chip_bg))
            unread.setTextColor(getColor(if (noticeFilterUnread) R.color.white else R.color.primary))
            unread.text = "Chưa đọc · ${clubNotices.count { it.unread }}"
            renderNoticeCards(list, clubNotices.filter { !noticeFilterUnread || it.unread }, false)
        }
        all.setOnClickListener { noticeFilterUnread = false; render() }
        unread.setOnClickListener { noticeFilterUnread = true; render() }
        view.findViewById<TextView>(R.id.mark_all_read).setOnClickListener { clubNotices.indices.forEach { i -> clubNotices[i] = clubNotices[i].copy(unread = false) }; render() }
        view.findViewById<TextView>(R.id.open_admin_notice_history).setOnClickListener { showNoticeHistory() }
        render()
    }

    private fun renderNoticeCards(list: LinearLayout, items: List<ClubNotice>, admin: Boolean, query: String = "") {
        list.removeAllViews()
        val filtered = items.filter { it.title.contains(query, true) || it.body.contains(query, true) }
        if (filtered.isEmpty()) {
            list.addView(TextView(this).apply { text = "Không có thông báo phù hợp."; setTextColor(getColor(R.color.muted)); textSize = 12f; gravity = android.view.Gravity.CENTER; setPadding(12, 32, 12, 32) })
            return
        }
        filtered.forEach { notice ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = AppCompatResources.getDrawable(this@MainActivity, if (notice.unread && !admin) R.drawable.notice_tint_bg else R.drawable.card_bg)
                val density = resources.displayMetrics.density
                setPadding((16 * density).toInt(), (15 * density).toInt(), (16 * density).toInt(), (15 * density).toInt())
                val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = (12 * density).toInt() }
                layoutParams = params
            }
            card.addView(TextView(this).apply { text = (if (notice.unread && !admin) "•  " else "") + notice.title; setTextColor(getColor(R.color.ink)); textSize = 14f; setTypeface(typeface, android.graphics.Typeface.BOLD) })
            card.addView(TextView(this).apply { text = notice.body; setTextColor(getColor(R.color.muted)); textSize = 12f; setPadding(0, (7 * resources.displayMetrics.density).toInt(), 0, 0) })
            card.addView(TextView(this).apply { text = "${notice.time} · ${notice.sender}"; setTextColor(getColor(R.color.primary)); textSize = 10f; setPadding(0, (7 * resources.displayMetrics.density).toInt(), 0, 0) })
            card.setOnClickListener {
                val index = clubNotices.indexOf(notice)
                if (index >= 0) clubNotices[index] = notice.copy(unread = false)
                selectedNotice = notice.copy(unread = false)
                showNoticeDetail(selectedNotice!!, admin)
            }
            list.addView(card)
        }
    }

    private fun showNoticeCompose() {
        screenBack = { showNoticeHistory() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_compose, container, false)
        container.removeAllViews(); container.addView(view)
        val recipients = listOf("Toàn câu lạc bộ · 128 thành viên", "Ban Truyền thông · 48 thành viên", "Ban Kỹ thuật · 36 thành viên", "Ban Sự kiện · 28 thành viên", "Ban Hậu cần · 16 thành viên")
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
            if (title.isBlank()) { view.findViewById<EditText>(R.id.compose_title).error = "Nhập tiêu đề"; return@setOnClickListener }
            if (body.isBlank()) { view.findViewById<EditText>(R.id.compose_body).error = "Nhập nội dung thông báo"; return@setOnClickListener }
            val notice = ClubNotice(title, body, "Ban chủ nhiệm", "Vừa xong", recipients[spinner.selectedItemPosition], push = view.findViewById<CheckBox>(R.id.compose_push).isChecked)
            clubNotices.add(0, notice)
            selectedNotice = notice
            showNoticeSent(notice)
        }
    }

    private fun showNoticeHistory() {
        screenBack = null
        activeScreen = "notifications"
        teamsView = null; teamDetailView = null; memberListView = null; memberDetailView = null; memberFormView = null
        bottomNav.visibility = View.VISIBLE
        updateBottomNav(R.id.nav_notifications)
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_history, container, false)
        container.removeAllViews(); container.addView(view)
        val list = view.findViewById<LinearLayout>(R.id.history_list)
        val search = view.findViewById<EditText>(R.id.history_search)
        view.findViewById<Button>(R.id.history_compose).setOnClickListener { showNoticeCompose() }
        fun render() {
            view.findViewById<TextView>(R.id.history_heading).text = "Lịch sử đã gửi · ${clubNotices.size} thông báo"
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
        screenBack = { if (admin) showNoticeHistory() else showMemberNotices() }
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_notification_detail, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.detail_title).text = notice.title
        view.findViewById<TextView>(R.id.detail_body).text = notice.body
        view.findViewById<TextView>(R.id.detail_meta).text = "${notice.time} · ${notice.sender}"
        view.findViewById<TextView>(R.id.detail_audience).text = "Đã gửi đến ${notice.recipient}. ${if (notice.push) "Đã bật thông báo đẩy." else "Chỉ lưu trên bảng tin nội bộ."}"
        view.findViewById<TextView>(R.id.detail_back).setOnClickListener { if (admin) showNoticeHistory() else showMemberNotices() }
        view.findViewById<Button>(R.id.detail_history).text = if (admin) "Về lịch sử thông báo" else "Về bảng tin thông báo"
        view.findViewById<Button>(R.id.detail_history).setOnClickListener { if (admin) showNoticeHistory() else showMemberNotices() }
    }

    private fun showNoticeSent(notice: ClubNotice) {
        screenBack = { showNoticeHistory() }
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
        screenBack = null
        activeScreen = "admin_account"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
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
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_locked_account, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.locked_account_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.locked_account_home).setOnClickListener { showAdminAccount() }
    }

    private fun showChairTransfer() {
        activeScreen = "chair_transfer"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.chair_transfer_back).setOnClickListener { showAdminAccount() }
        view.findViewById<Button>(R.id.chair_transfer_continue).setOnClickListener { showTransferConfirmation() }
    }

    private fun showTransferConfirmation() {
        activeScreen = "transfer_confirmation"
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.qt_screen_chair_transfer_confirmation, container, false)
        container.removeAllViews(); container.addView(view)
        view.findViewById<TextView>(R.id.transfer_confirmation_back).setOnClickListener { showChairTransfer() }
    }

    private fun showRolePermission(member: MemberDetailDto) {
        activeScreen = "role_permission"
        teamsView = null; memberListView = null; memberDetailView = null; memberFormView = null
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
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(view.windowToken, 0)
            Toast.makeText(this, if (editing) "Đã cập nhật thành viên" else "Đã thêm thành viên", Toast.LENGTH_SHORT).show()
            if (editing) showDetail(member!!) else showList()
        }
        renderFormState(view, membersVm.state.value)
    }

    private fun renderFormState(view: View, state: MembersUiState) {
        val btn = view.findViewById<Button>(R.id.save_member)
        btn.isEnabled = !state.saving
        btn.text = if (state.saving) "Đang lưu..." else "Lưu thành viên"
    }
}







