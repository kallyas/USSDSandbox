package com.iden.ussdsandbox.ui.device

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.domain.model.SessionSnapshot
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * A horizontal breadcrumb of the session's visited steps. Tapping a chip rewinds
 * the dialog to that frame (time-travel debugging) so the tester can branch with
 * a different input from that point.
 */
@Composable
fun TimeTravelStrip(
    history: List<SessionSnapshot>,
    onSelect: (SessionSnapshot) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(history) { snapshot ->
            StepChip(snapshot = snapshot, isLatest = snapshot.stepIndex == history.lastIndex) {
                onSelect(snapshot)
            }
        }
    }
}

@Composable
private fun StepChip(snapshot: SessionSnapshot, isLatest: Boolean, onClick: () -> Unit) {
    val label = snapshot.triggeringInput?.let { "▸ $it" } ?: "DIAL"
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isLatest) SimulatorColors.DialogAction else SimulatorColors.DeviceScreen,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (isLatest) SimulatorColors.DeviceScreen else SimulatorColors.DialogText,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
