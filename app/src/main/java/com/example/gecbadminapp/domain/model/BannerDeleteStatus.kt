/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-20
 */
package com.example.gecbadminapp.domain.model

sealed interface BannerDeleteStatus {

    data object DeletingImage : BannerDeleteStatus

    data object RemovingRecord : BannerDeleteStatus

    data object RemovingRecordAfterImageFailure : BannerDeleteStatus

    data object Completed : BannerDeleteStatus

    data class CompletedWithImageFailure(val imageError: String) : BannerDeleteStatus

    data class RecordFailed(val reason: String?) : BannerDeleteStatus

    data class BothFailed(val imageError: String, val recordError: String?) : BannerDeleteStatus
}
