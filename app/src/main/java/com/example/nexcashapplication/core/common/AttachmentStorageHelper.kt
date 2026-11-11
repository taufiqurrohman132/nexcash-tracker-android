package com.example.nexcashapplication.core.common

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object AttachmentStorageHelper {

    suspend fun saveAttachmentToInternalStorage(
        context: Context,
        uri: Uri,
    ): SavedAttachment? = withContext(Dispatchers.IO) {
        runCatching {
            val contentResolver = context.contentResolver
            val originalName = queryFileName(context, uri) ?: "receipt_${System.currentTimeMillis()}.jpg"
            val extension = originalName.substringAfterLast('.', "jpg")
            val targetFileName = "attachment_${UUID.randomUUID()}.$extension"

            val attachmentsDir = File(context.filesDir, "attachments").apply {
                if (!exists()) mkdirs()
            }

            val destinationFile = File(attachmentsDir, targetFileName)

            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destinationFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return@runCatching null

            SavedAttachment(
                fileName = originalName,
                filePath = destinationFile.absolutePath,
                fileSize = destinationFile.length(),
            )
        }.getOrNull()
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    return cursor.getString(nameIndex)
                }
            }
        }
        return uri.path?.substringAfterLast('/')
    }

    fun deleteFile(filePath: String?): Boolean {
        if (filePath.isNullOrBlank()) return false
        return runCatching {
            val file = File(filePath)
            if (file.exists()) file.delete() else false
        }.getOrDefault(false)
    }
}

data class SavedAttachment(
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
)
