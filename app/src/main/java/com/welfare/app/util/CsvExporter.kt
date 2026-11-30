package com.welfare.app.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.local.entity.UserEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes the audit trail to Downloads/welfare-audit-<timestamp>.csv.
 * Uses MediaStore on API 29+ so we don't need WRITE_EXTERNAL_STORAGE permission.
 */
object CsvExporter {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun exportAudit(context: Context, history: List<StatusHistoryEntity>, users: Map<Long, UserEntity>): String {
        val csv = buildString {
            appendLine("timestamp,requestId,fromStatus,toStatus,actingUserId,actingUserName,description")
            history.forEach { h ->
                val user = users[h.actingUserId]
                appendLine(listOf(
                    dateFmt.format(Date(h.timestamp)),
                    h.requestId.toString(),
                    h.fromStatus?.name ?: "",
                    h.toStatus.name,
                    h.actingUserId.toString(),
                    csvEscape(user?.fullName ?: ""),
                    csvEscape(h.description)
                ).joinToString(","))
            }
        }
        val filename = "welfare-audit-${System.currentTimeMillis()}.csv"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) writeViaMediaStore(context, filename, csv)
        else writeViaLegacyDownloads(filename, csv)
    }

    private fun writeViaMediaStore(context: Context, filename: String, content: String): String {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, "text/csv")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create download entry")
        resolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return uri.toString()
    }

    private fun writeViaLegacyDownloads(filename: String, content: String): String {
        @Suppress("DEPRECATION")
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        dir.mkdirs()
        val file = File(dir, filename)
        FileOutputStream(file).use { it.write(content.toByteArray()) }
        return file.absolutePath
    }

    private fun csvEscape(s: String): String =
        if (s.contains(',') || s.contains('"') || s.contains('\n')) "\"${s.replace("\"", "\"\"")}\"" else s
}
