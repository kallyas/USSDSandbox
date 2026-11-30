package com.iden.ussdsandbox.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iden.ussdsandbox.domain.model.TraceLevel
import com.iden.ussdsandbox.ui.dial.DialScreen
import com.iden.ussdsandbox.ui.logs.LogsScreen
import com.iden.ussdsandbox.ui.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel

private enum class Tab(val label: String, val icon: ImageVector) {
    DIAL("Dial", Icons.Outlined.Dialpad),
    LOGS("Logs", Icons.Outlined.ReceiptLong),
    SETTINGS("Settings", Icons.Outlined.Tune),
}

/** App root: three destinations behind a Material 3 Expressive short navigation bar. */
@Composable
fun UssdSimulatorScreen(viewModel: UssdViewModel = koinViewModel()) {
    var tab by rememberSaveable { mutableStateOf(Tab.DIAL) }
    val logs by viewModel.traceLogs.collectAsStateWithLifecycle()
    val errorCount = logs.count { it.level == TraceLevel.ERROR }

    Scaffold(
        bottomBar = {
            ShortNavigationBar {
                Tab.entries.forEach { item ->
                    ShortNavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {
                            if (item == Tab.LOGS && errorCount > 0) {
                                BadgedBox(badge = { Badge { Text("$errorCount") } }) {
                                    Icon(item.icon, contentDescription = null)
                                }
                            } else {
                                Icon(item.icon, contentDescription = null)
                            }
                        },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            label = "tab",
        ) { current ->
            when (current) {
                Tab.DIAL -> DialScreen(viewModel, onOpenSettings = { tab = Tab.SETTINGS })
                Tab.LOGS -> LogsScreen(logs = logs, onClear = viewModel::clearLogs)
                Tab.SETTINGS -> SettingsScreen(viewModel)
            }
        }
    }
}
