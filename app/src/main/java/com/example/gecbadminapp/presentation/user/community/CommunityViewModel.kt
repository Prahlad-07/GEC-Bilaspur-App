/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-19
 */
package com.example.gecbadminapp.presentation.user.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.core.common.retainLastSuccess
import com.example.gecbadminapp.domain.model.Community
import com.example.gecbadminapp.domain.model.CommunityStats
import com.example.gecbadminapp.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val communityRepository: CommunityRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(CommunityUiState.CATEGORY_ALL)
    private val showStats = MutableStateFlow(true)
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val communitiesResource: Flow<Resource<List<Community>>> =
        retryTrigger
            .flatMapLatest { communityRepository.observeCommunities().asResource() }
            .retainLastSuccess()

    val uiState: StateFlow<CommunityUiState> = combine(
        communitiesResource,
        selectedCategory,
        showStats
    ) { resource, category, statsVisible ->
        val selection = CommunityUiState(
            selectedCategory = category,
            showStats = statsVisible
        )
        when (resource) {
            is Resource.Loading -> selection

            is Resource.Error -> selection.copy(
                isLoading = false,
                hasError = true,
                errorMessage = resource.message
            )

            is Resource.Success -> {
                val communities = resource.data
                selection.copy(
                    filteredCommunities = communities.filterByCategory(category),
                    stats = CommunityStats.from(communities),
                    isLoading = communities.isEmpty()
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CommunityUiState())

    fun onCategorySelect(category: String) {
        selectedCategory.value = category
    }

    fun onToggleStats() {
        showStats.update { !it }
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    private fun List<Community>.filterByCategory(category: String): List<Community> =
        if (category == CommunityUiState.CATEGORY_ALL) this else filter { it.category == category }
}
