/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2024-12-05
 */
package com.example.gecbadminapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import com.example.gecbadminapp.presentation.main.MainViewModel
import com.example.gecbadminapp.presentation.navigation.AppNavHost
import com.example.gecbadminapp.presentation.theme.GecbTheme
import com.example.gecbadminapp.presentation.theme.SystemBarsEffect
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GecbTheme {
                SystemBarsEffect(color = MaterialTheme.colorScheme.background)
                AppNavHost(startDestination = viewModel.startDestination)
            }
        }
    }
}
