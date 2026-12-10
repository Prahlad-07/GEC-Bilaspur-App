/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-12
 */
package com.example.gecbadminapp.domain.repository

interface MediaRepository {

    suspend fun uploadFacultyImage(imageUri: String): Result<String>

    suspend fun deleteFacultyImage(imageUrl: String): Result<Unit>

    suspend fun uploadNoticePdf(pdfUri: String): Result<String>

    suspend fun deleteNoticePdf(pdfUrl: String): Result<Unit>
}
