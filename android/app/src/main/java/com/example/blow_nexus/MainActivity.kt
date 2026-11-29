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

class MainActivity : AppCompatActivity() {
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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        showList()
    }

    private fun showList() {
        bottomNav.visibility = View.VISIBLE
        val view = layoutInflater.inflate(R.layout.screen_members, container, false)
        container.removeAllViews()
        container.addView(view)
        view.findViewById<TextView>(R.id.add_member).setOnClickListener { showForm(null) }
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
            val card = layoutInflater.inflate(R.layout.item_member, list, false)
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

    private fun statusLabel(status: String) = when (status) {
        "pending" -> "Chờ duyệt"
        "left" -> "Đã rời"
        "locked" -> "Bị khóa"
        else -> "Hoạt động"
    }

    private fun showDetail(member: Member) {
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.screen_member_detail, container, false)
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
    }

    private fun showForm(member: Member?) {
        editing = member != null
        bottomNav.visibility = View.GONE
        val view = layoutInflater.inflate(R.layout.screen_member_form, container, false)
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
