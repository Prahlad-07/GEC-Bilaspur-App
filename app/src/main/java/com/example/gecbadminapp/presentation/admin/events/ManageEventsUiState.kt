/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-12-15
 */
package com.example.gecbadminapp.presentation.admin.events

data class ManageEventsUiState(
    val communityItems: List<CommunityManagementItem> = emptyList()
)

data class CommunityManagementItem(
    val title: String,
    val clubId: String,
    val key: ClubKey,
    val description: String
)

enum class ClubKey {
    NSS,
    INT64T,
    CULTURAL,
    SPORTS,
    TPO,
    GDSC
}
