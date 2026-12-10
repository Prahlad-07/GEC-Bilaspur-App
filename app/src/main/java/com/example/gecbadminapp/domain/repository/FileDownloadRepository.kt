/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-17
 */
package com.example.gecbadminapp.domain.repository

interface FileDownloadRepository {

    fun enqueuePdfDownload(url: String, title: String): Result<Unit>
}
