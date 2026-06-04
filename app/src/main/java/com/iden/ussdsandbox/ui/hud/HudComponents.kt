package com.iden.ussdsandbox.ui.hud

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/** Uppercase metadata heading used throughout the HUD. */
@Composable
fun HudSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = SimulatorColors.HudTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = modifier.padding(vertical = 6.dp),
    )
}

/** A raised charcoal panel for grouping HUD content. */
@Composable
fun HudCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SimulatorColors.HudSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, SimulatorColors.HudBorder),
    ) {
        Box(modifier = Modifier.padding(12.dp)) { content() }
    }
}

/** A dark-styled text input consistent with the HUD palette. */
@Composable
fun HudTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            color = SimulatorColors.HudTextPrimary,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SimulatorColors.HudAccent,
            unfocusedBorderColor = SimulatorColors.HudBorder,
            focusedLabelColor = SimulatorColors.HudAccent,
            unfocusedLabelColor = SimulatorColors.HudTextSecondary,
            cursorColor = SimulatorColors.HudAccent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** A small colour-coded status dot. */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color),
    )
}
