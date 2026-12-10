/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-21
 */
package com.example.gecbadminapp.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri

private const val NO_APP_AVAILABLE = "No app found to handle this action"

fun Context.showToast(message: String, long: Boolean = false) {
    val duration = if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
    Toast.makeText(this, message, duration).show()
}

fun Context.openUrl(url: String, failureMessage: String = NO_APP_AVAILABLE): Boolean =
    launchSafely(Intent(Intent.ACTION_VIEW, url.toUri()), failureMessage)

fun Context.dialNumber(phoneNumber: String, failureMessage: String = NO_APP_AVAILABLE): Boolean =
    launchSafely(Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri()), failureMessage)

fun Context.composeEmail(
    address: String,
    subject: String? = null,
    failureMessage: String = NO_APP_AVAILABLE
): Boolean {
    val query = subject?.let { "?subject=${Uri.encode(it)}" }.orEmpty()
    return launchSafely(Intent(Intent.ACTION_SENDTO, "mailto:$address$query".toUri()), failureMessage)
}

fun Context.openMapSearch(query: String, failureMessage: String = NO_APP_AVAILABLE): Boolean =
    launchSafely(Intent(Intent.ACTION_VIEW, "geo:0,0?q=${Uri.encode(query)}".toUri()), failureMessage)

fun Context.shareText(
    subject: String,
    text: String,
    chooserTitle: String,
    failureMessage: String = NO_APP_AVAILABLE
): Boolean {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    return launchSafely(Intent.createChooser(sendIntent, chooserTitle), failureMessage)
}

private fun Context.launchSafely(intent: Intent, failureMessage: String): Boolean =
    try {
        startActivity(intent)
        true
    } catch (exception: RuntimeException) {
        showToast(failureMessage)
        false
    }
