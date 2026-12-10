/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-25
 */
package com.example.gecbadminapp.presentation.admin.banner

import com.example.gecbadminapp.domain.model.Banner

data class ManageBannerUiState(
    val imageUri: String? = null,
    val isUploading: Boolean = false,
    val isDeleting: Boolean = false,
    val uploadStatus: String? = null,
    val deleteStatus: String? = null,
    val isLoading: Boolean = true,
    val banners: List<Banner> = emptyList()
)
