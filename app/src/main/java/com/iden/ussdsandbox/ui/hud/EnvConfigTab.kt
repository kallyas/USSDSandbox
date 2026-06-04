package com.iden.ussdsandbox.ui.hud

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.data.local.entity.MockProfileEntity
import com.iden.ussdsandbox.data.local.entity.TargetConfigEntity
import com.iden.ussdsandbox.domain.model.FaultMode
import com.iden.ussdsandbox.domain.model.OperatorCode
import com.iden.ussdsandbox.domain.model.ProtocolStrategy
import com.iden.ussdsandbox.domain.model.SimulatorSettings
import com.iden.ussdsandbox.ui.UssdViewModel
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * Tab 2 — the environment configuration controls: protocol strategy, target
 * endpoint, identity-spoofing parameters, latency slider, fault injector, and
 * quick-apply chips for the persisted targets and mock profiles.
 */
@Composable
fun EnvConfigTab(
    settings: SimulatorSettings,
    targets: List<TargetConfigEntity>,
    profiles: List<MockProfileEntity>,
    viewModel: UssdViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HudSectionTitle("Protocol Strategy")
        HudDropdown(
            label = "Gateway dialect",
            selected = settings.strategy,
            options = ProtocolStrategy.entries,
            optionLabel = { "${it.displayName} — ${it.description}" },
            onSelect = viewModel::setStrategy,
        )

        if (settings.strategy == ProtocolStrategy.CUSTOM) {
            CustomConfigEditor(settings, viewModel)
        }

        HudSectionTitle("Target Endpoint")
        HudTextField(
            value = settings.targetUrl,
            onValueChange = viewModel::setTargetUrl,
            label = "Target URL",
            keyboardType = KeyboardType.Uri,
        )
        SavedTargets(targets, viewModel)

        HudSectionTitle("Identity Spoofing")
        HudTextField(
            value = settings.phoneNumber,
            onValueChange = viewModel::setPhoneNumber,
            label = "MSISDN / Phone number",
            keyboardType = KeyboardType.Phone,
        )
        HudTextField(
            value = settings.serviceCode,
            onValueChange = viewModel::setServiceCode,
            label = "Service shortcode (e.g. *165#)",
        )
        HudDropdown(
            label = "Operator (network code)",
            selected = settings.operator,
            options = OperatorCode.DEFAULTS,
            optionLabel = OperatorCode::display,
            onSelect = viewModel::setOperator,
        )
        SavedProfiles(profiles, viewModel)
        SaveCurrentRow(settings, viewModel)

        HudSectionTitle("Network Interceptor")
        LatencyControl(settings.syntheticLatencyMs, viewModel::setLatency)
        HudDropdown(
            label = "HTTP fault injection",
            selected = settings.faultMode,
            options = FaultMode.entries,
            optionLabel = FaultMode::label,
            onSelect = viewModel::setFaultMode,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LatencyControl(latencyMs: Long, onChange: (Long) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Synthetic latency",
                color = SimulatorColors.HudTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${latencyMs}ms",
                color = SimulatorColors.HudAccent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
        Slider(
            value = latencyMs.toFloat(),
            onValueChange = { onChange(it.toLong()) },
            valueRange = 0f..SimulatorSettings.MAX_LATENCY_MS.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = SimulatorColors.HudAccent,
                activeTrackColor = SimulatorColors.HudAccent,
                inactiveTrackColor = SimulatorColors.HudBorder,
            ),
        )
    }
}

@Composable
private fun SavedTargets(targets: List<TargetConfigEntity>, viewModel: UssdViewModel) {
    if (targets.isEmpty()) return
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(targets, key = { it.id }) { target ->
            ApplyChip(
                title = target.name,
                subtitle = target.strategy,
                onApply = { viewModel.applyTarget(target) },
                onDelete = { viewModel.deleteTarget(target) },
            )
        }
    }
}

@Composable
private fun SavedProfiles(profiles: List<MockProfileEntity>, viewModel: UssdViewModel) {
    if (profiles.isEmpty()) return
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(profiles, key = { it.id }) { profile ->
            ApplyChip(
                title = profile.name,
                subtitle = "${profile.msisdn} · ${profile.networkCode}",
                onApply = { viewModel.applyProfile(profile) },
                onDelete = { viewModel.deleteProfile(profile) },
            )
        }
    }
}

@Composable
private fun SaveCurrentRow(settings: SimulatorSettings, viewModel: UssdViewModel) {
    var targetName by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HudTextField(
                value = targetName,
                onValueChange = { targetName = it },
                label = "Save endpoint as…",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                enabled = targetName.isNotBlank(),
                onClick = {
                    viewModel.saveTarget(
                        TargetConfigEntity(
                            name = targetName.trim(),
                            url = settings.targetUrl,
                            strategy = settings.strategy.name,
                        ),
                    )
                    targetName = ""
                },
            ) { Text("Save", fontSize = 12.sp) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            HudTextField(
                value = profileName,
                onValueChange = { profileName = it },
                label = "Save profile as…",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                enabled = profileName.isNotBlank(),
                onClick = {
                    viewModel.saveProfile(
                        MockProfileEntity(
                            name = profileName.trim(),
                            msisdn = settings.phoneNumber,
                            networkCode = settings.operator.code,
                            serviceCode = settings.serviceCode,
                        ),
                    )
                    profileName = ""
                },
            ) { Text("Save", fontSize = 12.sp) }
        }
    }
}

@Composable
private fun ApplyChip(title: String, subtitle: String, onApply: () -> Unit, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SimulatorColors.HudSurfaceElevated,
        modifier = Modifier.clickable(onClick = onApply),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        ) {
            Column {
                Text(title, color = SimulatorColors.HudTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = SimulatorColors.HudTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Delete",
                tint = SimulatorColors.HudTextSecondary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .height(16.dp)
                    .clickable(onClick = onDelete),
            )
        }
    }
}

@Composable
private fun CustomConfigEditor(settings: SimulatorSettings, viewModel: UssdViewModel) {
    val config = settings.customConfig
    HudCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HudSectionTitle("Custom Mapper")
            HudTextField(
                value = config.messageKey,
                onValueChange = { viewModel.setCustomConfig(config.copy(messageKey = it)) },
                label = "JSON message key",
            )
            HudTextField(
                value = config.statusKey,
                onValueChange = { viewModel.setCustomConfig(config.copy(statusKey = it)) },
                label = "JSON status key",
            )
            HudTextField(
                value = config.closeValues,
                onValueChange = { viewModel.setCustomConfig(config.copy(closeValues = it)) },
                label = "Status values that close the session (CSV)",
            )
            HudTextField(
                value = config.closeRegex,
                onValueChange = { viewModel.setCustomConfig(config.copy(closeRegex = it)) },
                label = "Raw-text close regex",
            )
            HudTextField(
                value = config.stripRegex,
                onValueChange = { viewModel.setCustomConfig(config.copy(stripRegex = it)) },
                label = "Raw-text strip-prefix regex",
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Parse as JSON",
                    color = SimulatorColors.HudTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.Switch(
                    checked = config.asJson,
                    onCheckedChange = { viewModel.setCustomConfig(config.copy(asJson = it)) },
                )
            }
        }
    }
}
