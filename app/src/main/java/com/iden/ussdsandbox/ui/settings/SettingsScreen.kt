package com.iden.ussdsandbox.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iden.ussdsandbox.domain.model.OperatorCode
import com.iden.ussdsandbox.domain.model.ProtocolStrategy
import com.iden.ussdsandbox.ui.UssdViewModel

/** Where requests go, which dialect they speak, and who the simulated subscriber is. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: UssdViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Settings") }, windowInsets = WindowInsets(0))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle("Gateway")
            Field(settings.targetUrl, viewModel::setTargetUrl, "Endpoint URL", KeyboardType.Uri)
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(Modifier.selectableGroup()) {
                    ProtocolStrategy.entries.forEach { strategy ->
                        val selected = settings.strategy == strategy
                        ListItem(
                            headlineContent = { Text(strategy.displayName) },
                            supportingContent = { Text(strategy.description) },
                            leadingContent = { RadioButton(selected = selected, onClick = null) },
                            colors = ListItemDefaults.colors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                            ),
                            modifier = Modifier.selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { viewModel.setStrategy(strategy) },
                            ),
                        )
                    }
                }
            }

            if (settings.strategy == ProtocolStrategy.CUSTOM) {
                SectionTitle("Custom mapper")
                val config = settings.customConfig
                val update = viewModel::setCustomConfig
                ListItem(
                    headlineContent = { Text("Response is JSON") },
                    trailingContent = {
                        Switch(checked = config.asJson, onCheckedChange = { update(config.copy(asJson = it)) })
                    },
                )
                if (config.asJson) {
                    Field(config.messageKey, { update(config.copy(messageKey = it)) }, "Message key")
                    Field(config.statusKey, { update(config.copy(statusKey = it)) }, "Status key")
                    Field(config.closeValues, { update(config.copy(closeValues = it)) }, "Values that end the session")
                } else {
                    Field(config.closeRegex, { update(config.copy(closeRegex = it)) }, "Regex that ends the session")
                    Field(config.stripRegex, { update(config.copy(stripRegex = it)) }, "Prefix regex to strip")
                }
            }

            SectionTitle("Subscriber")
            Field(settings.phoneNumber, viewModel::setPhoneNumber, "Phone number", KeyboardType.Phone)
            OperatorPicker(selected = settings.operator, onSelect = viewModel::setOperator)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp),
    )
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OperatorPicker(selected: OperatorCode, onSelect: (OperatorCode) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.display,
            onValueChange = {},
            readOnly = true,
            label = { Text("Network") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            OperatorCode.DEFAULTS.forEach { operator ->
                DropdownMenuItem(
                    text = { Text(operator.display) },
                    onClick = {
                        onSelect(operator)
                        expanded = false
                    },
                )
            }
        }
    }
}
