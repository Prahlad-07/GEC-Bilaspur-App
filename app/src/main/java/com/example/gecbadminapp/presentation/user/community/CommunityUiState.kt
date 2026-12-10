/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-18
 */
package com.example.gecbadminapp.presentation.user.community

import com.example.gecbadminapp.domain.model.Community
import com.example.gecbadminapp.domain.model.CommunityStats

data class CommunityUiState(
    val filteredCommunities: List<Community> = emptyList(),
    val stats: CommunityStats = CommunityStats(),
    val selectedCategory: String = CATEGORY_ALL,
    val showStats: Boolean = true,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val errorMessage: String? = null
) {
    companion object {
        const val CATEGORY_ALL = "All"
    }
}
