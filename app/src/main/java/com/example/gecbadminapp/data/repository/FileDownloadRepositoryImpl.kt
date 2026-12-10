/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-18
 */
package com.example.gecbadminapp.data.repository

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.core.net.toUri
import com.example.gecbadminapp.domain.repository.FileDownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class FileDownloadRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : FileDownloadRepository {

    override fun enqueuePdfDownload(url: String, title: String): Result<Unit> =
        runCatching {
            val displayName = "$title$PDF_EXTENSION"
            val fileName = "${title.toSafeFileName()}$PDF_EXTENSION"
            val request = DownloadManager.Request(url.toUri())
                .setTitle(displayName)
                .setDescription(DOWNLOAD_DESCRIPTION)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)
            Unit
        }

    private fun String.toSafeFileName(): String =
        replace(unsafeFileNameCharacters, "_").trim().ifEmpty { FALLBACK_FILE_NAME }

    private companion object {
        const val PDF_EXTENSION = ".pdf"
        const val DOWNLOAD_DESCRIPTION = "Downloading notice..."
        const val FALLBACK_FILE_NAME = "notice"
        val unsafeFileNameCharacters = Regex("[\\\\/:*?\"<>|]")
    }
}
