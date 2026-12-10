/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-03-24
 */
package com.example.gecbadminapp.data.remote.cloudinary

import android.app.Application
import com.cloudinary.android.MediaManager
import com.example.gecbadminapp.core.initializer.AppInitializer
import javax.inject.Inject

class CloudinaryInitializer @Inject constructor(
    private val config: CloudinaryConfig
) : AppInitializer {

    override fun initialize(application: Application) {
        val settings = HashMap<String, String>()
        settings[KEY_CLOUD_NAME] = config.cloudName
        if (config.hasCredentials) {
            settings[KEY_API_KEY] = config.apiKey
            settings[KEY_API_SECRET] = config.apiSecret
        }
        MediaManager.init(application, settings)
    }

    private companion object {
        const val KEY_CLOUD_NAME = "cloud_name"
        const val KEY_API_KEY = "api_key"
        const val KEY_API_SECRET = "api_secret"
    }
}
