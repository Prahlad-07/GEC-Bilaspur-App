/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-03
 */
package com.example.gecbadminapp.domain.model

data class Banner(
    val id: String,
    val imageUrl: String,
    val publicId: String,
    val timestamp: Long = 0L
)
