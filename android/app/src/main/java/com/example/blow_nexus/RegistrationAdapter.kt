@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@SuppressLint("SetTextI18n", "NotifyDataSetChanged")
class RegistrationAdapter : RecyclerView.Adapter<RegistrationAdapter.VH>() {

    private var items: List<Registration> = emptyList()
    private val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi"))

    fun submit(list: List<Registration>) { items = list; notifyDataSetChanged() }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val avatar: TextView = v.findViewById(R.id.tvAvatar)
        val name: TextView = v.findViewById(R.id.tvMemberName)
        val info: TextView = v.findViewById(R.id.tvMemberInfo)
        val at: TextView = v.findViewById(R.id.tvRegisteredAt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_registration, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val r = items[position]
        // Chữ cái đầu của tên riêng (từ cuối), bỏ phần trong ngoặc
        h.avatar.text = r.memberName.substringBefore("(").trim()
            .split(" ").lastOrNull()?.firstOrNull()?.uppercase() ?: "?"
        h.name.text = r.memberName
        h.info.text = "MSSV ${r.studentId} · ${r.email}"
        h.at.text = fmt.format(Date(r.registeredAt))
    }
}
