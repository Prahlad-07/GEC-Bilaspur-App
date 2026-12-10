/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-03
 */
package com.example.gecbadminapp.presentation.user.community.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.gecbadminapp.domain.repository.CommunityRepository
import com.example.gecbadminapp.presentation.navigation.UserDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class CommunityDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    communityRepository: CommunityRepository
) : ViewModel() {

    val uiState: StateFlow<CommunityDetailUiState> = MutableStateFlow(
        CommunityDetailUiState(
            community = savedStateHandle
                .get<String>(UserDestination.CommunityDetail.ARG_COMMUNITY_ID)
                ?.let(communityRepository::getCommunity)
        )
    ).asStateFlow()
}
