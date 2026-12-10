/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-18
 */
package com.example.gecbadminapp.presentation.admin.events.club

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.domain.repository.CommunityRepository
import com.example.gecbadminapp.presentation.navigation.AppDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class ManageClubViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    communityRepository: CommunityRepository
) : ViewModel() {

    val uiState: StateFlow<ManageClubUiState> = MutableStateFlow(
        savedStateHandle.get<String>(AppDestination.ManageClub.ARG_CLUB_ID)
            ?.let(communityRepository::getCommunity)
            ?.let { community -> ManageClubUiState(title = "Manage ${community.name} Screen") }
            ?: ManageClubUiState()
    ).asStateFlow()
}
