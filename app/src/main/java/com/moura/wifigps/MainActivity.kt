package com.moura.wifigps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.moura.wifigps.ui.navigation.WifiGpsNavHost
import com.moura.wifigps.ui.theme.WifiGPSTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WifiGPSTheme {
                WifiGpsNavHost(navController = rememberNavController())
            }
        }
    }
}
