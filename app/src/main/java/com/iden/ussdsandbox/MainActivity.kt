package com.iden.ussdsandbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.iden.ussdsandbox.ui.UssdSimulatorScreen
import com.iden.ussdsandbox.ui.theme.SimulatorColors
import com.iden.ussdsandbox.ui.theme.USSDSandboxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate(); swaps the splash theme for the app theme.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            USSDSandboxTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SimulatorColors.CanvasBackground,
                ) {
                    UssdSimulatorScreen()
                }
            }
        }
    }
}
