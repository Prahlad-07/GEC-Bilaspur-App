/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-04-08
 */
package com.example.gecbadminapp.data.remote.cloudinary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CloudinaryUrlParserTest {

    @Test
    fun imagePublicIdKeepsFolderAndDropsExtension() {
        val url = "https://res.cloudinary.com/demo/image/upload/v1712345678/faculty_images/abc123.jpg"

        assertEquals("faculty_images/abc123", CloudinaryUrlParser.imagePublicId(url))
    }

    @Test
    fun imagePublicIdWithoutFolder() {
        val url = "https://res.cloudinary.com/demo/image/upload/v1/banner_one.png"

        assertEquals("banner_one", CloudinaryUrlParser.imagePublicId(url))
    }

    @Test
    fun imagePublicIdIsNullWhenTheUrlHasNoVersion() {
        assertNull(CloudinaryUrlParser.imagePublicId("https://example.com/picture.jpg"))
        assertNull(CloudinaryUrlParser.imagePublicId(""))
    }

    @Test
    fun rawPublicIdKeepsFolderAndDropsExtension() {
        val url = "https://res.cloudinary.com/demo/raw/upload/v1712345678/ManageNotices/pdf_171_ab12cd34.pdf"

        assertEquals("ManageNotices/pdf_171_ab12cd34", CloudinaryUrlParser.rawPublicId(url))
    }

    @Test
    fun rawPublicIdIsEmptyWhenTheUrlIsNotAnUploadUrl() {
        assertEquals("", CloudinaryUrlParser.rawPublicId("https://example.com/files/notice.pdf"))
        assertEquals("", CloudinaryUrlParser.rawPublicId("https://res.cloudinary.com/demo/raw/upload/v1"))
        assertEquals("", CloudinaryUrlParser.rawPublicId(""))
    }
}
