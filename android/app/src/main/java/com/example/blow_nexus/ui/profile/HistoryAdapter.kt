package com.example.blow_nexus.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.blow_nexus.R
import com.example.blow_nexus.core.logic.HistoryStatus
import com.example.blow_nexus.databinding.TvItemHistoryBinding

data class HistoryRow(val eventId: Int, val title: String, val dateLabel: String, val status: HistoryStatus)

class HistoryAdapter : ListAdapter<HistoryRow, HistoryAdapter.VH>(Diff) {

    class VH(val b: TvItemHistoryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(TvItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = getItem(position)
        val ctx = holder.itemView.context
        val label = ctx.getString(
            when (row.status) {
                HistoryStatus.PRESENT -> R.string.hist_present
                HistoryStatus.ABSENT -> R.string.hist_absent
                HistoryStatus.UPCOMING -> R.string.hist_upcoming
            }
        )
        holder.b.tvHistoryTitle.text = row.title
        holder.b.tvHistoryMeta.text = "${row.dateLabel} · $label"
    }

    private object Diff : DiffUtil.ItemCallback<HistoryRow>() {
        override fun areItemsTheSame(a: HistoryRow, b: HistoryRow) = a.eventId == b.eventId
        override fun areContentsTheSame(a: HistoryRow, b: HistoryRow) = a == b
    }
}
