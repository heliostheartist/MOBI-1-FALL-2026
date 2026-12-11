package com.example.blow_nexus

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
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
    private lateinit var container: FrameLayout
    private lateinit var bottomNav: View
    private var selectedMember: Member? = null
    private var selectedTeam: ClubTeam? = null
    private var editing = false
    private var query = ""
    private var departmentFilter = "Tất cả ban"
    private var roleFilter = "Tất cả vai trò"
    private var statusFilter = "active"
    private var departmentChip = "Tất cả ban"
    private var roleChip = "Vai trò"
    private var statusChip = "Hoạt động"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        container = findViewById(R.id.screen_container)
        bottomNav = findViewById(R.id.bottom_navigation)
        findViewById<View>(R.id.nav_teams).setOnClickListener { showTeams() }
        findViewById<View>(R.id.nav_profile).setOnClickListener { showAdminAccount() }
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
        updateBottomNav(R.id.nav_teams)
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
            if (selectedMember != null && editing) showDetail(selectedMember!!) else showList()
        } else super.onBackPressed()
    }
}
