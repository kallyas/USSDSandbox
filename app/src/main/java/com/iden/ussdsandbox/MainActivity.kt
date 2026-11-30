package com.iden.ussdsandbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.iden.ussdsandbox.ui.UssdSimulatorScreen
import com.iden.ussdsandbox.ui.theme.USSDSandboxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate(); swaps the splash theme for the app theme.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            USSDSandboxTheme {
                UssdSimulatorScreen()
            }
        }
    }
}
