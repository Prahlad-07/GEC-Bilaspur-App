/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-18
 */
package com.example.gecbadminapp.presentation.user.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gecbadminapp.core.common.Resource
import com.example.gecbadminapp.core.common.asResource
import com.example.gecbadminapp.domain.repository.BannerRepository
import com.example.gecbadminapp.domain.repository.CollegeInfoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    bannerRepository: BannerRepository,
    collegeInfoRepository: CollegeInfoRepository
) : ViewModel() {

    private val stats = collegeInfoRepository.getCollegeStats()

    val uiState: StateFlow<HomeUiState> =
        bannerRepository.observeBanners()
            .asResource()
            .mapNotNull { resource ->
                when (resource) {
                    Resource.Loading -> null
                    is Resource.Success -> HomeUiState(isLoading = false, banners = resource.data, stats = stats)
                    is Resource.Error -> HomeUiState(isLoading = false, stats = stats)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(stats = stats))
}
