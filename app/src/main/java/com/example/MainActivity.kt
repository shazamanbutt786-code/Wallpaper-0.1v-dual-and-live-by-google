package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.ads.AdMobManager
import com.example.ui.AppContent
import com.example.ui.theme.LuminaWallsTheme

class MainActivity : ComponentActivity() {

    private lateinit var adMobManager: AdMobManager

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        adMobManager = AdMobManager(applicationContext).apply { initialize() }
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            LuminaWallsTheme {
                AppContent(
                    windowSizeClass = windowSizeClass,
                    adMobManager = adMobManager
                )
            }
        }
    }
}
