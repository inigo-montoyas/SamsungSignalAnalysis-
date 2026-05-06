package com.samsung.networkdiag.ui.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.samsung.networkdiag.databinding.ItemCallDropBinding
import com.samsung.networkdiag.model.CallDropEvent
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class CallDropAdapter : ListAdapter<CallDropEvent, CallDropAdapter.ViewHolder>(Diff) {

    private val fmt = SimpleDateFormat("MMM dd HH:mm:ss", Locale.getDefault())

    inner class ViewHolder(private val b: ItemCallDropBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(event: CallDropEvent) {
            b.tvTimestamp.text = fmt.format(Date(event.timestampMs))
            b.tvNetwork.text = event.networkType
            b.tvRootCause.text = event.rootCause.replace('_', ' ')
            b.tvRsrp.text = event.rsrp?.let { "${it} dBm" } ?: "N/A"
            val durSec = TimeUnit.MILLISECONDS.toSeconds(event.callDurationMs)
            b.tvDuration.text = if (durSec < 60) "${durSec}s" else "${durSec / 60}m ${durSec % 60}s"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemCallDropBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    object Diff : DiffUtil.ItemCallback<CallDropEvent>() {
        override fun areItemsTheSame(a: CallDropEvent, b: CallDropEvent) = a.id == b.id
        override fun areContentsTheSame(a: CallDropEvent, b: CallDropEvent) = a == b
    }
}
