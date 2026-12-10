/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-17
 */
package com.example.gecbadminapp.presentation.user.home

import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.CollegeStat

data class HomeUiState(
    val isLoading: Boolean = true,
    val banners: List<Banner> = emptyList(),
    val stats: List<CollegeStat> = emptyList()
)
