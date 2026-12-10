/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-19
 */
package com.example.gecbadminapp.core.initializer

import android.app.Application

fun interface AppInitializer {
    fun initialize(application: Application)
}
