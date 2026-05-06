package com.samsung.networkdiag.ui.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.samsung.networkdiag.databinding.ItemSetupFailureBinding
import com.samsung.networkdiag.model.CallSetupFailureEvent
import java.text.SimpleDateFormat
import java.util.*

class SetupFailureAdapter : ListAdapter<CallSetupFailureEvent, SetupFailureAdapter.ViewHolder>(Diff) {

    private val fmt = SimpleDateFormat("MMM dd HH:mm:ss", Locale.getDefault())

    inner class ViewHolder(private val b: ItemSetupFailureBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(event: CallSetupFailureEvent) {
            b.tvTimestamp.text = fmt.format(Date(event.timestampMs))
            b.tvDirection.text = event.direction
            b.tvLabel.text = event.humanReadableLabel
            b.tvRsrp.text = event.rsrp?.let { "${it} dBm" } ?: "No signal"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemSetupFailureBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    object Diff : DiffUtil.ItemCallback<CallSetupFailureEvent>() {
        override fun areItemsTheSame(a: CallSetupFailureEvent, b: CallSetupFailureEvent) = a.id == b.id
        override fun areContentsTheSame(a: CallSetupFailureEvent, b: CallSetupFailureEvent) = a == b
    }
}
