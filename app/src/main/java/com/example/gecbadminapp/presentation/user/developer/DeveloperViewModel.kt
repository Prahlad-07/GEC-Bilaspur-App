/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-06
 */
package com.example.gecbadminapp.presentation.user.developer

import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.domain.model.DeveloperProfile
import com.example.gecbadminapp.domain.repository.CollegeInfoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class DeveloperViewModel @Inject constructor(
    collegeInfoRepository: CollegeInfoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(collegeInfoRepository.getDeveloperProfile().toUiState())
    val uiState: StateFlow<DeveloperUiState> = _uiState.asStateFlow()
}

private fun DeveloperProfile.toUiState(): DeveloperUiState =
    DeveloperUiState(
        name = name,
        role = role,
        bio = bio,
        skills = skills,
        techStack = techStack,
        links = links
    )
