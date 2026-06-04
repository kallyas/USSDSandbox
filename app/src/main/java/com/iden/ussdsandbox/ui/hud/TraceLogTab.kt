package com.iden.ussdsandbox.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iden.ussdsandbox.domain.model.TraceLevel
import com.iden.ussdsandbox.domain.model.TraceLog
import com.iden.ussdsandbox.ui.theme.SimulatorColors

/**
 * Tab 1 — the real-time, scannable network trace log. Each row shows method,
 * timestamp, status and latency; tapping expands a copyable request/response
 * deep-dive frame.
 */
@Composable
fun TraceLogTab(logs: List<TraceLog>, onClear: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HudSectionTitle("Network Trace Log", modifier = Modifier.weight(1f))
            TextButton(onClick = onClear) {
                Text("CLEAR", color = SimulatorColors.HudAccent, fontSize = 12.sp)
            }
        }

        if (logs.isEmpty()) {
            EmptyHint("No traffic captured yet. Dial a session to begin.")
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(logs, key = { it.id }) { log -> TraceLogRow(log) }
        }
    }
}

@Composable
private fun TraceLogRow(log: TraceLog) {
    var expanded by remember(log.id) { mutableStateOf(false) }
    val statusColor = log.level.color()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { expanded = !expanded },
        color = SimulatorColors.HudSurface,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(statusColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = log.method,
                    color = SimulatorColors.HudTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = log.statusLabel,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${log.latencyMillis}ms",
                    color = SimulatorColors.HudTextSecondary,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.padding(top = 2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = log.formattedTime,
                    color = SimulatorColors.HudTextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = log.strategy.displayName,
                    color = SimulatorColors.HudTextSecondary,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = log.url,
                color = SimulatorColors.HudTextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 1,
            )

            if (expanded) {
                Spacer(Modifier.padding(top = 8.dp))
                HorizontalDivider(color = SimulatorColors.HudBorder)
                PayloadFrame("REQUEST HEADERS", log.requestHeaders)
                PayloadFrame("REQUEST BODY", log.requestBody)
                PayloadFrame("RESPONSE BODY", log.responseBody.ifBlank { "<empty>" })
                log.errorDetail?.let { PayloadFrame("ERROR / EXCEPTION", it, isError = true) }
            }
        }
    }
}

@Composable
private fun PayloadFrame(label: String, content: String, isError: Boolean = false) {
    Column(modifier = Modifier.padding(top = 10.dp)) {
        Text(
            text = label,
            color = if (isError) SimulatorColors.StatusError else SimulatorColors.HudTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.padding(top = 4.dp))
        SelectionContainer {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SimulatorColors.HudBackground)
                    .padding(10.dp),
            ) {
                Text(
                    text = content.ifBlank { "<empty>" },
                    color = if (isError) SimulatorColors.StatusError else SimulatorColors.HudTextPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, color = SimulatorColors.HudTextSecondary, fontSize = 13.sp)
    }
}

private fun TraceLevel.color(): Color = when (this) {
    TraceLevel.SUCCESS -> SimulatorColors.StatusSuccess
    TraceLevel.WARNING -> SimulatorColors.StatusWarning
    TraceLevel.ERROR -> SimulatorColors.StatusError
}
