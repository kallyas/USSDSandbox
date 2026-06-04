package com.iden.ussdsandbox.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iden.ussdsandbox.ui.UssdViewModel
import com.iden.ussdsandbox.ui.theme.SimulatorColors

private enum class HudTab(val label: String) {
    TRACE("Network Trace"),
    ENVIRONMENT("Environment"),
    MACROS("Macros"),
}

/**
 * The strict dark-mode developer control HUD that lives in the bottom sheet.
 * A header (visible in the collapsed peek) tops a [TabRow] switching between the
 * trace log, environment configs and saved macros.
 */
@Composable
fun DeveloperHud(viewModel: UssdViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val logs by viewModel.traceLogs.collectAsStateWithLifecycle()
    val targets by viewModel.targets.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val macros by viewModel.macros.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .background(SimulatorColors.HudBackground),
    ) {
        HudHeader(
            strategyLabel = settings.strategy.displayName,
            logCount = logs.size,
            latencyMs = settings.syntheticLatencyMs,
            faultActive = settings.faultMode != com.iden.ussdsandbox.domain.model.FaultMode.NONE,
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SimulatorColors.HudSurface,
            contentColor = SimulatorColors.HudAccent,
        ) {
            HudTab.entries.forEachIndexed { index, tab ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            tab.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedTab == index) {
                                SimulatorColors.HudAccent
                            } else {
                                SimulatorColors.HudTextSecondary
                            },
                        )
                    },
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            when (HudTab.entries[selectedTab]) {
                HudTab.TRACE -> TraceLogTab(logs = logs, onClear = viewModel::clearLogs)
                HudTab.ENVIRONMENT -> EnvConfigTab(
                    settings = settings,
                    targets = targets,
                    profiles = profiles,
                    viewModel = viewModel,
                )
                HudTab.MACROS -> MacrosTab(
                    macros = macros,
                    onRun = viewModel::runMacro,
                    onSave = viewModel::saveMacro,
                    onDelete = viewModel::deleteMacro,
                )
            }
        }
    }
}

@Composable
private fun HudHeader(
    strategyLabel: String,
    logCount: Int,
    latencyMs: Long,
    faultActive: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DEVELOPER HUD",
                color = SimulatorColors.HudTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.5.sp,
            )
            Text(
                text = strategyLabel,
                color = SimulatorColors.HudAccent,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
        }
        if (latencyMs > 0) {
            StatusDot(SimulatorColors.StatusWarning)
            Spacer(Modifier.width(4.dp))
            Text("${latencyMs}ms", color = SimulatorColors.HudTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.width(12.dp))
        }
        if (faultActive) {
            StatusDot(SimulatorColors.StatusError)
            Spacer(Modifier.width(4.dp))
            Text("FAULT", color = SimulatorColors.StatusError, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(12.dp))
        }
        StatusDot(SimulatorColors.StatusSuccess)
        Spacer(Modifier.width(4.dp))
        Text("$logCount logs", color = SimulatorColors.HudTextSecondary, fontSize = 11.sp)
    }
}
