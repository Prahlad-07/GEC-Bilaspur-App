/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-21
 */
package com.example.gecbadminapp.presentation.user.contact

import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.domain.model.ContactDirectory
import com.example.gecbadminapp.domain.repository.CollegeInfoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class ContactViewModel @Inject constructor(
    collegeInfoRepository: CollegeInfoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(collegeInfoRepository.getContactDirectory().toUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()
}

private fun ContactDirectory.toUiState(): ContactUiState =
    ContactUiState(
        primaryPhone = primaryPhone,
        primaryEmail = primaryEmail,
        contacts = contacts,
        departments = departments,
        officeHours = officeHours
    )
