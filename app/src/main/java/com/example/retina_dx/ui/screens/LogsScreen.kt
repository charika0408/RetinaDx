package com.example.retina_dx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.retina_dx.model.RiskLevel
import com.example.retina_dx.model.ScanLogEntry
import com.example.retina_dx.network.AnalyzerConfig
import com.example.retina_dx.network.RetinaApiService
import com.example.retina_dx.ui.theme.RetinaPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Backs the "AUDIT" button on Home and "LOGS" button on Results.
 * Pulls from the backend's /logs endpoint - only meaningful when
 * AnalyzerConfig.DEMO_MODE == false, since the demo analyzer never talks
 * to a server to log anything.
 */
@Composable
fun LogsScreen(onBack: () -> Unit) {
    var entries by remember { mutableStateOf<List<ScanLogEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (AnalyzerConfig.DEMO_MODE) {
            loading = false
            error = "Audit log needs the real backend. Set AnalyzerConfig.DEMO_MODE = false to see scan history here."
        } else {
            RetinaApiService.fetchLogs { result ->
                loading = false
                result.fold(
                    onSuccess = { entries = it },
                    onFailure = { error = it.message ?: "Could not load the audit log." }
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetinaPalette.Background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text("← BACK", color = RetinaPalette.AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Audit Log", color = RetinaPalette.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Recent screenings processed by the backend.", color = RetinaPalette.TextSecondary, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(20.dp))

        when {
            loading -> Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RetinaPalette.AccentTeal)
            }
            error != null -> Text(text = error ?: "", color = RetinaPalette.TextSecondary, fontSize = 13.sp)
            entries.isEmpty() -> Text(text = "No scans logged yet.", color = RetinaPalette.TextMuted, fontSize = 13.sp)
            else -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                entries.forEach { entry ->
                    LogRow(entry)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun LogRow(entry: ScanLogEntry) {
    val color = if (entry.riskLevel == RiskLevel.LOW_RISK) RetinaPalette.Success else RetinaPalette.Warning
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(RetinaPalette.Surface)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = entry.scanId, color = RetinaPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(text = "%.1f%%".format(entry.confidence), color = RetinaPalette.TextSecondary, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = entry.drGrade, color = RetinaPalette.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${entry.filename} · Quality ${entry.imageQuality}/100 · ${formatTimestamp(entry.timestamp)}",
            color = RetinaPalette.TextMuted,
            fontSize = 11.sp
        )
    }
}

private fun formatTimestamp(millis: Long): String {
    if (millis <= 0) return "—"
    return SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(millis))
}
