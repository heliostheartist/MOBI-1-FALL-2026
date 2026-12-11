@file:Suppress("PackageDirectoryMismatch")

package com.example.clb

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R

sealed class Row {
    data class Header(val title: String, val count: Int) : Row()
    data class Item(val event: Event, val featured: Boolean) : Row()
}

/** Gồm: tiêu đề tháng, thẻ nổi bật (sự kiện đầu tiên), và các thẻ thường. */
@SuppressLint("SetTextI18n", "NotifyDataSetChanged")
class EventAdapter(private val onClick: (Event) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<Row> = emptyList()

    fun submit(events: List<Event>) {
        val out = mutableListOf<Row>()
        var first = true
        events.groupBy { it.monthKey() }.forEach { (_, list) ->     // groupBy giữ nguyên thứ tự
            out += Row.Header(list.first().monthTitle(), list.size)
            list.forEach { out += Row.Item(it, first); first = false }
        }
        rows = out
        notifyDataSetChanged()
    }

    override fun getItemCount() = rows.size

    override fun getItemViewType(position: Int) = when (val r = rows[position]) {
        is Row.Header -> 0
        is Row.Item -> if (r.featured) 1 else 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return when (viewType) {
            0 -> HeaderVH(inf.inflate(R.layout.item_month_header, parent, false))
            1 -> FeaturedVH(inf.inflate(R.layout.item_event_featured, parent, false))
            else -> ItemVH(inf.inflate(R.layout.item_event, parent, false))
        }
    }

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, position: Int) {
        val admin = Session.isAdmin
        when (val r = rows[position]) {
            is Row.Header -> (h as HeaderVH).apply {
                month.text = r.title
                count.text = "${r.count} sự kiện"
            }
            is Row.Item -> {
                val e = r.event
                h.itemView.setOnClickListener { onClick(e) }
                if (h is FeaturedVH) {
                    h.tag.text = e.category
                    h.meta.text = "${e.dayMonth()} / ${e.timeRange()} / ${e.roomShort()}"
                    h.reg.text = "${e.registered}/${e.capacity} đăng ký"
                    h.cta.text = if (admin) "Quản lý sự kiện →" else "Xem chi tiết →"
                } else if (h is ItemVH) {
                    val b = e.badge(!admin)
                    h.date.text = e.dayMonth()
                    h.title.text = e.name
                    h.sub.text = "${e.startTime()} · ${e.placeShort()} · ${e.registered}/${e.capacity}"
                    h.link.text = "${b.label} →"
                    h.link.setTextColor(b.linkColor)
                }
            }
        }
    }

    class HeaderVH(v: View) : RecyclerView.ViewHolder(v) {
        val month: TextView = v.findViewById(R.id.tvMonth)
        val count: TextView = v.findViewById(R.id.tvCount)
    }
    class FeaturedVH(v: View) : RecyclerView.ViewHolder(v) {
        val tag: TextView = v.findViewById(R.id.tvTag)
        val meta: TextView = v.findViewById(R.id.tvMeta)
        val reg: TextView = v.findViewById(R.id.tvReg)
        val cta: TextView = v.findViewById(R.id.tvCta)
    }
    class ItemVH(v: View) : RecyclerView.ViewHolder(v) {
        val date: TextView = v.findViewById(R.id.tvDate)
        val title: TextView = v.findViewById(R.id.tvTitle)
        val sub: TextView = v.findViewById(R.id.tvSub)
        val link: TextView = v.findViewById(R.id.tvLink)
    }
}
