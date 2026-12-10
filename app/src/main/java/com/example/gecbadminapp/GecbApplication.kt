/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-04
 */
package com.example.gecbadminapp

import android.app.Application
import com.example.gecbadminapp.core.initializer.AppInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class GecbApplication : Application() {

    @Inject
    lateinit var initializers: Set<@JvmSuppressWildcards AppInitializer>

    override fun onCreate() {
        super.onCreate()
        initializers.forEach { it.initialize(this) }
    }
}
