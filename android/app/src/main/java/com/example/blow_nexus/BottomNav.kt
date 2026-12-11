@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.app.Activity
import android.content.res.ColorStateList
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.blow_nexus.R

/** Thanh điều hướng dưới theo Figma. Chỉ tab "Sự kiện" thuộc module này; các tab khác báo "module khác". */
object BottomNav {
    private class Tab(val label: String, val icon: Int)

    private val member = listOf(
        Tab("Trang chủ", R.drawable.ic_home),
        Tab("Sự kiện", R.drawable.ic_event),
        Tab("Quét QR", R.drawable.ic_qr),
        Tab("Thông báo", R.drawable.ic_bell),
        Tab("Cá nhân", R.drawable.ic_person),
    )
    private val admin = listOf(
        Tab("Tổng quan", R.drawable.ic_dashboard),
        Tab("Ban", R.drawable.ic_group),
        Tab("Sự kiện", R.drawable.ic_event),
        Tab("Thông báo", R.drawable.ic_bell),
        Tab("Cá nhân", R.drawable.ic_person),
    )
    private val itemIds = intArrayOf(R.id.navItem0, R.id.navItem1, R.id.navItem2, R.id.navItem3, R.id.navItem4)
    private val iconIds = intArrayOf(R.id.navIcon0, R.id.navIcon1, R.id.navIcon2, R.id.navIcon3, R.id.navIcon4)
    private val labelIds = intArrayOf(R.id.navLabel0, R.id.navLabel1, R.id.navLabel2, R.id.navLabel3, R.id.navLabel4)

    fun bind(activity: Activity, isAdmin: Boolean) {
        val tabs = if (isAdmin) admin else member
        val selected = if (isAdmin) 2 else 1
        val teal = ContextCompat.getColor(activity, R.color.clb_primary)
        val gray = ContextCompat.getColor(activity, R.color.clb_text_secondary)

        tabs.forEachIndexed { i, tab ->
            val item = activity.findViewById<View>(itemIds[i])
            val icon = item.findViewById<ImageView>(iconIds[i])
            val label = item.findViewById<TextView>(labelIds[i])
            val color = if (i == selected) teal else gray
            icon.setImageResource(tab.icon)
            icon.imageTintList = ColorStateList.valueOf(color)
            label.text = tab.label
            label.setTextColor(color)
            item.setBackgroundResource(if (i == selected) R.drawable.bg_nav_selected else 0)
            item.setOnClickListener {
                if (i != selected) Toast.makeText(activity, "${tab.label}: thuộc module khác", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
