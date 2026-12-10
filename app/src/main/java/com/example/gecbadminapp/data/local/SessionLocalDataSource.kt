/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-01-10
 */
package com.example.gecbadminapp.data.local

import android.content.SharedPreferences
import androidx.core.content.edit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionLocalDataSource @Inject constructor(
    private val preferences: SharedPreferences
) {

    var isAdmin: Boolean
        get() = preferences.getBoolean(KEY_IS_ADMIN, false)
        set(value) {
            preferences.edit { putBoolean(KEY_IS_ADMIN, value) }
        }

    companion object {
        const val PREFERENCES_NAME = "AppPrefs"
        private const val KEY_IS_ADMIN = "isAdmin"
    }
}
