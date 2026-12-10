/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-28
 */
package com.example.gecbadminapp.data.remote.firebase

import android.app.Application
import com.example.gecbadminapp.core.initializer.AppInitializer
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import javax.inject.Inject

class AppCheckInitializer @Inject constructor() : AppInitializer {

    override fun initialize(application: Application) {
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )
    }
}
