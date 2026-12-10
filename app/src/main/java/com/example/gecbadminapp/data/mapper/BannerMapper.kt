/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-07
 */
package com.example.gecbadminapp.data.mapper

import com.example.gecbadminapp.data.remote.firestore.FirestoreSchema.Banners
import com.example.gecbadminapp.data.remote.firestore.long
import com.example.gecbadminapp.data.remote.firestore.textOrNull
import com.example.gecbadminapp.domain.model.Banner
import com.google.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.toBannerOrNull(): Banner? {
    val imageUrl = textOrNull(Banners.IMAGE_URL) ?: return null
    val publicId = textOrNull(Banners.PUBLIC_ID) ?: return null
    return Banner(
        id = id,
        imageUrl = imageUrl,
        publicId = publicId,
        timestamp = long(Banners.TIMESTAMP)
    )
}

internal fun bannerFields(imageUrl: String, publicId: String, timestamp: Long): Map<String, Any> =
    mapOf(
        Banners.IMAGE_URL to imageUrl,
        Banners.PUBLIC_ID to publicId,
        Banners.TIMESTAMP to timestamp
    )
