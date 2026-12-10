/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-17
 */
package com.example.gecbadminapp.data.remote.cloudinary

import androidx.core.net.toUri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.core.coroutines.MainDispatcher
import java.io.IOException
import java.util.Base64
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject

@Singleton
class CloudinaryDataSource @Inject constructor(
    private val httpClient: OkHttpClient,
    private val config: CloudinaryConfig,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) {

    fun uploadUnsignedImage(imageUri: String, uploadPreset: String): Flow<UnsignedUploadEvent> =
        callbackFlow {
            val finished = AtomicBoolean(false)
            val callback = object : UploadCallback {
                override fun onStart(requestId: String?) {
                    trySend(UnsignedUploadEvent.Started)
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                    if (totalBytes > 0) {
                        val percent = (bytes * PERCENT_SCALE / totalBytes).toInt().coerceIn(0, PERCENT_SCALE)
                        trySend(UnsignedUploadEvent.Progress(percent))
                    }
                }

                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    finished.set(true)
                    val secureUrl = resultData?.get(FIELD_SECURE_URL) as? String
                    val publicId = resultData?.get(FIELD_PUBLIC_ID) as? String
                    if (secureUrl != null && publicId != null) {
                        trySend(UnsignedUploadEvent.Succeeded(secureUrl, publicId))
                        close()
                    } else {
                        close(CloudinaryException(MESSAGE_MISSING_RESULT))
                    }
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    finished.set(true)
                    close(CloudinaryException(error?.description ?: MESSAGE_UNKNOWN_ERROR))
                }

                override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                    trySend(UnsignedUploadEvent.Rescheduled(error?.description ?: MESSAGE_UNKNOWN_REASON))
                }
            }

            val requestId = MediaManager.get()
                .upload(imageUri.toUri())
                .unsigned(uploadPreset)
                .callback(callback)
                .dispatch()

            awaitClose {
                MediaManager.get().unregisterCallback(callback)
                if (!finished.get()) {
                    MediaManager.get().cancelRequest(requestId)
                }
            }
        }
            .buffer(Channel.UNLIMITED)
            .flowOn(mainDispatcher)

    suspend fun uploadSignedImage(bytes: ByteArray, uploadPreset: String, folder: String): String =
        withContext(ioDispatcher) {
            val dataUri = DATA_URI_PREFIX + Base64.getEncoder().encodeToString(bytes)
            val parameters = mapOf(
                PARAM_FOLDER to folder,
                PARAM_UPLOAD_PRESET to uploadPreset
            )
            executeSignedUpload(CloudinaryConfig.RESOURCE_IMAGE, parameters) {
                addFormDataPart(PARAM_FILE, dataUri)
            }
        }

    suspend fun uploadSignedRawFile(
        bytes: ByteArray,
        uploadPreset: String,
        folder: String,
        publicId: String,
        fileName: String,
        mimeType: String
    ): String =
        withContext(ioDispatcher) {
            val parameters = mapOf(
                PARAM_FOLDER to folder,
                PARAM_PUBLIC_ID to publicId,
                PARAM_UPLOAD_PRESET to uploadPreset
            )
            val fileBody: RequestBody = bytes.toRequestBody(mimeType.toMediaType())
            executeSignedUpload(CloudinaryConfig.RESOURCE_RAW, parameters) {
                addFormDataPart(PARAM_FILE, fileName, fileBody)
            }
        }

    suspend fun destroy(resourceType: String, publicId: String) {
        withContext(ioDispatcher) {
            requireCredentials()
            val signedParameters = mapOf(
                PARAM_PUBLIC_ID to publicId,
                PARAM_TIMESTAMP to currentTimestamp()
            )
            val body = FormBody.Builder().apply {
                signedParameters.forEach { (name, value) -> add(name, value) }
                add(PARAM_API_KEY, config.apiKey)
                add(PARAM_SIGNATURE, CloudinarySigner.sign(signedParameters, config.apiSecret))
            }.build()

            val request = Request.Builder()
                .url(endpoint(resourceType, ACTION_DESTROY))
                .post(body)
                .build()

            httpClient.newCall(request).await().use { response ->
                if (!response.isSuccessful) {
                    val payload = response.body?.string().orEmpty()
                    throw CloudinaryException(describeFailure(payload, response))
                }
            }
        }
    }

    private suspend fun executeSignedUpload(
        resourceType: String,
        parameters: Map<String, String>,
        addFile: MultipartBody.Builder.() -> Unit
    ): String {
        requireCredentials()
        val signedParameters = parameters + (PARAM_TIMESTAMP to currentTimestamp())
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .apply {
                addFile()
                signedParameters.forEach { (name, value) -> addFormDataPart(name, value) }
                addFormDataPart(PARAM_API_KEY, config.apiKey)
                addFormDataPart(PARAM_SIGNATURE, CloudinarySigner.sign(signedParameters, config.apiSecret))
            }
            .build()

        val request = Request.Builder()
            .url(endpoint(resourceType, ACTION_UPLOAD))
            .post(body)
            .build()

        return httpClient.newCall(request).await().use { response ->
            val payload = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw CloudinaryException("Upload failed: ${describeFailure(payload, response)}")
            }
            val secureUrl = runCatching { JSONObject(payload).optString(FIELD_SECURE_URL) }.getOrDefault("")
            if (secureUrl.isEmpty()) {
                throw CloudinaryException("Upload failed: $MESSAGE_MISSING_RESULT")
            }
            secureUrl
        }
    }

    private fun describeFailure(payload: String, response: Response): String {
        val apiMessage = runCatching {
            JSONObject(payload).optJSONObject(FIELD_ERROR)?.optString(FIELD_MESSAGE)
        }.getOrNull()
        return when {
            !apiMessage.isNullOrBlank() -> apiMessage
            response.message.isNotBlank() -> response.message
            else -> "HTTP ${response.code}"
        }
    }

    private fun requireCredentials() {
        if (!config.hasCredentials) {
            throw CloudinaryException(MESSAGE_MISSING_CREDENTIALS)
        }
    }

    private fun endpoint(resourceType: String, action: String): String =
        "$BASE_URL/${config.cloudName}/$resourceType/$action"

    private fun currentTimestamp(): String = (System.currentTimeMillis() / MILLIS_PER_SECOND).toString()

    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun Call.await(): Response =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { cancel() }
            enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    continuation.resume(response) { response.close() }
                }
            })
        }

    private companion object {
        const val BASE_URL = "https://api.cloudinary.com/v1_1"
        const val ACTION_UPLOAD = "upload"
        const val ACTION_DESTROY = "destroy"

        const val PARAM_FILE = "file"
        const val PARAM_FOLDER = "folder"
        const val PARAM_PUBLIC_ID = "public_id"
        const val PARAM_UPLOAD_PRESET = "upload_preset"
        const val PARAM_TIMESTAMP = "timestamp"
        const val PARAM_API_KEY = "api_key"
        const val PARAM_SIGNATURE = "signature"

        const val FIELD_SECURE_URL = "secure_url"
        const val FIELD_PUBLIC_ID = "public_id"
        const val FIELD_ERROR = "error"
        const val FIELD_MESSAGE = "message"

        const val DATA_URI_PREFIX = "data:image/jpeg;base64,"
        const val PERCENT_SCALE = 100
        const val MILLIS_PER_SECOND = 1000L

        const val MESSAGE_MISSING_RESULT = "Missing URL or Public ID"
        const val MESSAGE_UNKNOWN_ERROR = "Unknown error"
        const val MESSAGE_UNKNOWN_REASON = "Unknown"
        const val MESSAGE_MISSING_CREDENTIALS =
            "Cloudinary credentials are missing. Add them to secrets.properties"
    }
}
