/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-06-16
 */
package com.example.gecbadminapp.testing

import com.example.gecbadminapp.domain.model.Banner
import com.example.gecbadminapp.domain.model.BannerDeleteStatus
import com.example.gecbadminapp.domain.model.BannerUploadStatus
import com.example.gecbadminapp.domain.repository.BannerRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class FakeBannerRepository : BannerRepository {

    val uploadStatuses = Channel<BannerUploadStatus>(Channel.UNLIMITED)
    val deleteStatuses = Channel<BannerDeleteStatus>(Channel.UNLIMITED)

    val uploadRequests = mutableListOf<String>()
    val deleteRequests = mutableListOf<Banner>()

    private val banners = MutableStateFlow<List<Banner>>(emptyList())

    fun emit(list: List<Banner>) {
        banners.value = list
    }

    override fun observeBanners(): Flow<List<Banner>> = banners

    override fun uploadBanner(imageUri: String): Flow<BannerUploadStatus> {
        uploadRequests += imageUri
        return uploadStatuses.receiveAsFlow()
    }

    override fun deleteBanner(banner: Banner): Flow<BannerDeleteStatus> {
        deleteRequests += banner
        return deleteStatuses.receiveAsFlow()
    }
}
