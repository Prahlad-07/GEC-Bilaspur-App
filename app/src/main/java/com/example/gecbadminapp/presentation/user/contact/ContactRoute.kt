/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-23
 */
package com.example.gecbadminapp.presentation.user.contact

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gecbadminapp.core.util.composeEmail
import com.example.gecbadminapp.core.util.dialNumber
import com.example.gecbadminapp.core.util.openMapSearch
import com.example.gecbadminapp.core.util.openUrl
import com.example.gecbadminapp.domain.model.CollegeContact
import com.example.gecbadminapp.domain.model.ContactChannel

private const val WEBSITE_URL_PREFIX = "https://"

@Composable
fun ContactRoute(
    viewModel: ContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ContactScreen(
        uiState = uiState,
        onContactClick = { contact -> context.openContact(contact) },
        onCallNowClick = { context.dialNumber(uiState.primaryPhone) },
        onSendEmailClick = { context.composeEmail(uiState.primaryEmail) },
        onDepartmentPhoneClick = { department -> context.dialNumber(department.phone) },
        onDepartmentEmailClick = { department -> context.composeEmail(department.email) }
    )
}

private fun Context.openContact(contact: CollegeContact) {
    when (contact.channel) {
        ContactChannel.PHONE -> dialNumber(contact.value)
        ContactChannel.EMAIL -> composeEmail(contact.value)
        ContactChannel.ADDRESS -> openMapSearch(contact.value)
        ContactChannel.WEBSITE -> openUrl(WEBSITE_URL_PREFIX + contact.value)
    }
}
