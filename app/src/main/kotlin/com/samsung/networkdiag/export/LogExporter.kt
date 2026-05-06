package com.samsung.networkdiag.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.samsung.networkdiag.db.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class LogExporter(
    private val context: Context,
    private val repository: EventRepository
) {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HHmmss", Locale.US)

    suspend fun exportCsv(daysBack: Int = 30): Intent = withContext(Dispatchers.IO) {
        val (start, end) = dateRange(daysBack)
        val drops = repository.getDropsInRange(start, end)
        val switches = repository.getSwitchesInRange(start, end)
        val failures = repository.getFailuresInRange(start, end)

        val file = File(exportDir(), "network_log_${dateFormat.format(Date())}.csv")
        file.bufferedWriter().use { writer ->
            writer.appendLine("## Call Drops")
            writer.appendLine("id,timestamp_ms,network_type,rsrp,rsrq,rssnr,cqi,cell_id,mcc,mnc,duration_ms,root_cause")
            drops.forEach { e ->
                writer.appendLine("${e.id},${e.timestampMs},${e.networkType},${e.rsrp},${e.rsrq},${e.rssnr},${e.cqi},${e.cellId?.csv()},${e.mcc},${e.mnc},${e.callDurationMs},${e.rootCause}")
            }

            writer.appendLine()
            writer.appendLine("## Network Switches")
            writer.appendLine("id,timestamp_ms,from_network,to_network,rsrp,triggered_by_drop")
            switches.forEach { e ->
                writer.appendLine("${e.id},${e.timestampMs},${e.fromNetworkType},${e.toNetworkType},${e.rsrp},${e.triggeredByCallDrop}")
            }

            writer.appendLine()
            writer.appendLine("## Call Setup Failures")
            writer.appendLine("id,timestamp_ms,direction,cause_category,failure_type,rsrp,network_type,service_state,sim_state,duration_ms,label")
            failures.forEach { e ->
                writer.appendLine("${e.id},${e.timestampMs},${e.direction},${e.causeCategory},${e.failureType},${e.rsrp},${e.networkType},${e.serviceState},${e.simState},${e.durationInStateMs},${e.humanReadableLabel.csv()}")
            }
        }

        buildShareIntent(file, "text/csv")
    }

    suspend fun exportJson(daysBack: Int = 30): Intent = withContext(Dispatchers.IO) {
        val (start, end) = dateRange(daysBack)
        val drops = repository.getDropsInRange(start, end)
        val switches = repository.getSwitchesInRange(start, end)
        val failures = repository.getFailuresInRange(start, end)

        val file = File(exportDir(), "network_log_${dateFormat.format(Date())}.json")
        file.bufferedWriter().use { writer ->
            writer.write(buildJsonString(drops, switches, failures))
        }

        buildShareIntent(file, "application/json")
    }

    private fun exportDir(): File {
        val dir = File(context.externalCacheDir, "exports")
        dir.mkdirs()
        return dir
    }

    private fun buildShareIntent(file: File, mimeType: String): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun dateRange(daysBack: Int): Pair<Long, Long> {
        val end = System.currentTimeMillis()
        val start = end - daysBack * 24 * 60 * 60 * 1000L
        return start to end
    }

    private fun String.csv() = if (contains(',') || contains('"')) "\"${replace("\"", "\"\"")}\"" else this

    private fun buildJsonString(
        drops: List<com.samsung.networkdiag.model.CallDropEvent>,
        switches: List<com.samsung.networkdiag.model.NetworkSwitchEvent>,
        failures: List<com.samsung.networkdiag.model.CallSetupFailureEvent>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("{")
        sb.appendLine("  \"export_timestamp_ms\": ${System.currentTimeMillis()},")
        sb.appendLine("  \"call_drops\": [")
        drops.forEachIndexed { i, e ->
            sb.append("    {\"id\":${e.id},\"timestamp_ms\":${e.timestampMs},\"network_type\":\"${e.networkType}\",\"rsrp\":${e.rsrp},\"rsrq\":${e.rsrq},\"root_cause\":\"${e.rootCause}\"}")
            if (i < drops.lastIndex) sb.append(",")
            sb.appendLine()
        }
        sb.appendLine("  ],")
        sb.appendLine("  \"network_switches\": [")
        switches.forEachIndexed { i, e ->
            sb.append("    {\"id\":${e.id},\"timestamp_ms\":${e.timestampMs},\"from\":\"${e.fromNetworkType}\",\"to\":\"${e.toNetworkType}\"}")
            if (i < switches.lastIndex) sb.append(",")
            sb.appendLine()
        }
        sb.appendLine("  ],")
        sb.appendLine("  \"call_setup_failures\": [")
        failures.forEachIndexed { i, e ->
            sb.append("    {\"id\":${e.id},\"timestamp_ms\":${e.timestampMs},\"direction\":\"${e.direction}\",\"cause_category\":\"${e.causeCategory}\",\"failure_type\":\"${e.failureType}\",\"label\":\"${e.humanReadableLabel}\"}")
            if (i < failures.lastIndex) sb.append(",")
            sb.appendLine()
        }
        sb.appendLine("  ]")
        sb.append("}")
        return sb.toString()
    }
}
