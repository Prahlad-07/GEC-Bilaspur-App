/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-15
 */
package com.example.gecbadminapp.data.local

import android.content.ContentResolver
import android.provider.OpenableColumns
import androidx.core.net.toUri
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.domain.model.FileTooLargeException
import com.example.gecbadminapp.domain.model.FileUnreadableException
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class ContentFileReader @Inject constructor(
    private val contentResolver: ContentResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun sizeOf(uri: String): Long? = withContext(ioDispatcher) {
        runCatching {
            contentResolver.query(uri.toUri(), arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    val column = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (column >= 0 && cursor.moveToFirst() && !cursor.isNull(column)) {
                        cursor.getLong(column)
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }

    suspend fun readBytes(uri: String, maxBytes: Long): ByteArray = withContext(ioDispatcher) {
        val stream = contentResolver.openInputStream(uri.toUri()) ?: throw FileUnreadableException()
        stream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(BUFFER_SIZE)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxBytes) {
                    throw FileTooLargeException((maxBytes / BYTES_PER_MEGABYTE).toInt())
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }
    }

    private companion object {
        const val BUFFER_SIZE = 16 * 1024
        const val BYTES_PER_MEGABYTE = 1024L * 1024L
    }
}
