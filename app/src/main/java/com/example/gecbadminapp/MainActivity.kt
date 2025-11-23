package com.example.gecbadminapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.navigation.compose.rememberNavController
import com.example.gecbadminapp.R.style.Theme_GECBAdminApp
import com.example.gecbadminapp.navigation.NavGraph
import com.example.gecbadminapp.ui.theme.GECBAdminAppTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.firebase.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import dagger.hilt.android.AndroidEntryPoint

@Suppress("DEPRECATION")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(Theme_GECBAdminApp)

        super.onCreate(savedInstanceState)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )
        enableEdgeToEdge()

        setContent {
            GECBAdminAppTheme {
                val systemUiController = rememberSystemUiController()
                val background = MaterialTheme.colorScheme.background
                SideEffect {
                    systemUiController.setSystemBarsColor(
                        color = background,
                        darkIcons = true
                    )
                }

                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
