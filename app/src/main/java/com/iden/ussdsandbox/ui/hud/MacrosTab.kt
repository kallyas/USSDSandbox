package com.iden.ussdsandbox.ui.hud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.data.local.entity.MacroEntity
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * Tab 3 — saved automation macros. Each row replays a recorded deep-navigation
 * keystroke sequence with one tap; a form below records new macros.
 */
@Composable
fun MacrosTab(
    macros: List<MacroEntity>,
    onRun: (MacroEntity) -> Unit,
    onSave: (MacroEntity) -> Unit,
    onDelete: (MacroEntity) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HudSectionTitle("Saved Macros")
        if (macros.isEmpty()) {
            Text(
                "No macros yet. Record a navigation pathway below.",
                color = SimulatorColors.HudTextSecondary,
                fontSize = 13.sp,
            )
        } else {
            macros.forEach { macro ->
                MacroRow(macro = macro, onRun = { onRun(macro) }, onDelete = { onDelete(macro) })
            }
        }

        Spacer(Modifier.height(8.dp))
        HudSectionTitle("Record New Macro")
        NewMacroForm(onSave = onSave)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MacroRow(macro: MacroEntity, onRun: () -> Unit, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SimulatorColors.HudSurface,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(macro.name, color = SimulatorColors.HudTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    text = "${macro.serviceCode} ▸ ${macro.steps.joinToString(" ▸ ")}",
                    color = SimulatorColors.HudTextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
            }
            IconButton(onClick = onRun) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Run", tint = SimulatorColors.StatusSuccess)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = SimulatorColors.HudTextSecondary)
            }
        }
    }
}

@Composable
private fun NewMacroForm(onSave: (MacroEntity) -> Unit) {
    var name by remember { mutableStateOf("") }
    var serviceCode by remember { mutableStateOf("*165#") }
    var steps by remember { mutableStateOf("") }

    HudCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HudTextField(value = name, onValueChange = { name = it }, label = "Macro name")
            HudTextField(value = serviceCode, onValueChange = { serviceCode = it }, label = "Service shortcode")
            HudTextField(
                value = steps,
                onValueChange = { steps = it },
                label = "Steps (space or comma separated, e.g. 1 4 1 1234)",
            )
            OutlinedButton(
                enabled = name.isNotBlank() && steps.isNotBlank(),
                onClick = {
                    val parsed = steps.split(",", " ").map { it.trim() }.filter { it.isNotEmpty() }
                    onSave(
                        MacroEntity(
                            name = name.trim(),
                            serviceCode = serviceCode.trim(),
                            steps = parsed,
                        ),
                    )
                    name = ""
                    steps = ""
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SimulatorColors.HudAccent),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save Macro", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
