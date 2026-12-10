/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-18
 */
package com.example.gecbadminapp.domain.model

sealed interface BannerUploadStatus {

    data object Preparing : BannerUploadStatus

    data object Starting : BannerUploadStatus

    data class Uploading(val percent: Int) : BannerUploadStatus

    data class Rescheduled(val reason: String) : BannerUploadStatus

    data object Saving : BannerUploadStatus

    data class Completed(val banner: Banner) : BannerUploadStatus

    data class UploadFailed(val reason: String) : BannerUploadStatus

    data class SaveFailed(val reason: String?) : BannerUploadStatus
}
