/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-02-03
 */
package com.example.gecbadminapp.domain.model

class FileTooLargeException(
    val maxMegabytes: Int
) : Exception("File is larger than ${maxMegabytes}MB")

class FileUnreadableException(
    message: String = "Could not read the selected file"
) : Exception(message)
