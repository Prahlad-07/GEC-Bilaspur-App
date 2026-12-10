/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-16
 */
package com.example.gecbadminapp.presentation.admin.events

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class ManageEventsViewModel @Inject constructor() : ViewModel() {

    val uiState: StateFlow<ManageEventsUiState> =
        MutableStateFlow(ManageEventsUiState(communityItems = COMMUNITY_ITEMS)).asStateFlow()

    private companion object {
        val COMMUNITY_ITEMS = listOf(
            CommunityManagementItem(
                title = "NSS Events",
                clubId = "nss",
                key = ClubKey.NSS,
                description = "National Service Scheme"
            ),
            CommunityManagementItem(
                title = "INT64_T Events",
                clubId = "int64t",
                key = ClubKey.INT64T,
                description = "Programming Community"
            ),
            CommunityManagementItem(
                title = "Cultural Events",
                clubId = "cultural",
                key = ClubKey.CULTURAL,
                description = "Cultural Activities"
            ),
            CommunityManagementItem(
                title = "Sports Events",
                clubId = "sports",
                key = ClubKey.SPORTS,
                description = "Sports Activities"
            ),
            CommunityManagementItem(
                title = "TPO Events",
                clubId = "tpo",
                key = ClubKey.TPO,
                description = "Training & Placement"
            ),
            CommunityManagementItem(
                title = "GDSC Events",
                clubId = "gdsc",
                key = ClubKey.GDSC,
                description = "Google Developer Student Club"
            )
        )
    }
}
