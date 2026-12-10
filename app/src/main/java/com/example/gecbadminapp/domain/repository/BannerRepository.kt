/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-04
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.BannerDeleteStatus
import com.example.gecbadminapp.domain.model.BannerUploadStatus
import kotlinx.coroutines.flow.Flow

interface BannerRepository {

    fun observeBanners(): Flow<List<Banner>>

    fun uploadBanner(imageUri: String): Flow<BannerUploadStatus>

    fun deleteBanner(banner: Banner): Flow<BannerDeleteStatus>
}
