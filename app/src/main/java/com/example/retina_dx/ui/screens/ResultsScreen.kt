package com.example.retina_dx.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.retina_dx.model.AnalysisResult
import com.example.retina_dx.model.Biomarker
import com.example.retina_dx.model.RiskLevel
import com.example.retina_dx.model.Severity
import com.example.retina_dx.report.ReportExporter
import com.example.retina_dx.ui.theme.RetinaPalette

@Composable
fun ResultsScreen(
    result: AnalysisResult?,
    errorMessage: String?,
    onScanAnother: () -> Unit,
    onHome: () -> Unit = {},
    onOpenLogs: () -> Unit = {}
) {
    val context = LocalContext.current
    var heatmapOn by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetinaPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TopIconButton(glyph = "⌂", label = "HOME", onClick = onHome)
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Screening Results", color = RetinaPalette.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (result != null) {
                    Text(text = "SCAN: ${result.scanId}", color = RetinaPalette.TextMuted, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            TopIconButton(glyph = "☰", label = "LOGS", onClick = onOpenLogs)
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (errorMessage != null || result == null) {
            StatusCard(statusText = "ANALYSIS FAILED", statusColor = RetinaPalette.Danger, confidence = null)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMessage ?: "Analysis could not be completed. Please try again.",
                color = RetinaPalette.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        } else {
            val (statusText, statusColor) = when (result.riskLevel) {
                RiskLevel.LOW_RISK -> "LOW RISK" to RetinaPalette.Success
                RiskLevel.POSSIBLE_SIGNS_DETECTED -> "POSSIBLE SIGNS DETECTED" to RetinaPalette.Warning
                RiskLevel.UNKNOWN -> "RESULT UNAVAILABLE" to RetinaPalette.TextMuted
            }

            StatusCard(statusText = statusText, statusColor = statusColor, confidence = result.confidence)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = result.message.ifBlank { "The AI screening has finished analyzing the retinal image." },
                color = RetinaPalette.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
            HeatmapSection(result = result, heatmapOn = heatmapOn, onToggle = { heatmapOn = !heatmapOn })

            Spacer(modifier = Modifier.height(24.dp))
            BiomarkersSection(result = result)

            Spacer(modifier = Modifier.height(24.dp))
            RecommendationSection(result = result)

            Spacer(modifier = Modifier.height(24.dp))
            TelemetrySection(result = result)

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val uri = ReportExporter.generatePdf(context, result)
                        ReportExporter.openOrSharePdf(context, uri)
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RetinaPalette.AccentTeal)
                ) {
                    Text(text = "⬇ PDF REPORT", color = RetinaPalette.AccentTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = { ReportExporter.shareTextSummary(context, result) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RetinaPalette.Border)
                ) {
                    Text(text = "⤴ SHARE SUMMARY", color = RetinaPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "This screening result is generated by an AI prototype and is not a medical diagnosis.",
            color = RetinaPalette.TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Button(
            onClick = onScanAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 28.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RetinaPalette.AccentTeal,
                contentColor = RetinaPalette.Background
            )
        ) {
            Text(text = "SCAN ANOTHER IMAGE  📷", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TopIconButton(glyph: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Text(text = glyph, color = RetinaPalette.TextSecondary, fontSize = 16.sp)
        Text(text = label, color = RetinaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatusCard(statusText: String, statusColor: Color, confidence: Double?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RetinaPalette.Surface)
            .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(statusColor.copy(alpha = 0.15f))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(text = "● $statusText", color = statusColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp)
        }
        if (confidence != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "SCREENING CONFIDENCE", color = RetinaPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "${"%.1f".format(confidence)}%", color = RetinaPalette.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HeatmapSection(result: AnalysisResult, heatmapOn: Boolean, onToggle: () -> Unit) {
    val heatmapBitmap = remember(result.heatmapBase64, heatmapOn) {
        if (!heatmapOn) null
        else result.heatmapBase64?.let {
            try {
                val bytes = Base64.decode(it, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "AI ATTENTION HEATMAP") {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (heatmapOn) RetinaPalette.AccentTeal.copy(alpha = 0.15f) else RetinaPalette.SurfaceElevated)
                    .border(1.dp, if (heatmapOn) RetinaPalette.AccentTeal else RetinaPalette.Border, RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (heatmapOn) "HEATMAP ON" else "HEATMAP OFF",
                    color = if (heatmapOn) RetinaPalette.AccentTeal else RetinaPalette.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(RetinaPalette.Surface)
                .border(1.dp, RetinaPalette.Border, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (heatmapBitmap != null) {
                Image(
                    bitmap = heatmapBitmap.asImageBitmap(),
                    contentDescription = "AI attention heatmap",
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = if (result.heatmapBase64 == null) "Heatmap not available for this scan" else "Heatmap hidden",
                    color = RetinaPalette.TextMuted,
                    fontSize = 12.sp
                )
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RetinaPalette.Background.copy(alpha = 0.75f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = result.drGradeLabel, color = RetinaPalette.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            result.biomarkers.filter { it.key != "macular_edema_risk" }.forEach { b ->
                LegendChip(modifier = Modifier.weight(1f), label = b.label.split(" ").first(), count = b.count, severity = b.severity)
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun LegendChip(modifier: Modifier = Modifier, label: String, count: Int, severity: Severity) {
    val color = severityColor(severity)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(RetinaPalette.SurfaceElevated)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = label, color = RetinaPalette.TextSecondary, fontSize = 10.sp)
            Text(text = "$count", color = RetinaPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BiomarkersSection(result: AnalysisResult) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "RETINAL BIOMARKERS")
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(RetinaPalette.Surface)
                .border(1.dp, RetinaPalette.Border, RoundedCornerShape(14.dp))
                .padding(vertical = 12.dp)
        ) {
            MiniStat(modifier = Modifier.weight(1f), label = "GRADE", value = result.drGradeLabel.substringBefore(":"))
            MiniStat(modifier = Modifier.weight(1f), label = "VASCULATURE", value = result.vasculatureDensity?.let { "${it}%" } ?: "—")
            MiniStat(modifier = Modifier.weight(1f), label = "IMAGE QUALITY", value = result.imageQuality?.let { "$it/100" } ?: "—")
        }

        Spacer(modifier = Modifier.height(12.dp))

        result.biomarkers.forEach { b ->
            BiomarkerRow(b)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MiniStat(modifier: Modifier = Modifier, label: String, value: String) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = RetinaPalette.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = RetinaPalette.AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BiomarkerRow(biomarker: Biomarker) {
    val color = severityColor(biomarker.severity)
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
            Text(text = biomarker.label, color = RetinaPalette.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = biomarker.status, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = biomarker.description, color = RetinaPalette.TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun RecommendationSection(result: AnalysisResult) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "RECOMMENDATION")
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(RetinaPalette.SurfaceElevated)
                .border(1.dp, RetinaPalette.Border, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            val headline = result.recommendation.firstOrNull()
            if (headline != null) {
                Text(
                    text = "\u201c$headline\u201d",
                    color = RetinaPalette.AccentTeal,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            result.recommendation.drop(1).forEach { line ->
                Row(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(text = "•  ", color = RetinaPalette.TextMuted, fontSize = 13.sp)
                    Text(text = line, color = RetinaPalette.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun TelemetrySection(result: AnalysisResult) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "RETINA-DX CLINICAL TELEMETRY")
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(RetinaPalette.Surface)
                .border(1.dp, RetinaPalette.Border, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            TelemetryRow("ID", result.scanId)
            TelemetryRow("Confidence", result.confidence?.let { "%.1f%%".format(it) } ?: "—")
            TelemetryRow("DR Stage", result.drGradeLabel)
            TelemetryRow("Image Quality", result.imageQuality?.let { "$it/100" } ?: "—")
            TelemetryRow("Model", result.modelName)
            result.processingMs?.let { TelemetryRow("Processing Time", "${it} ms") }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(text = label, color = RetinaPalette.TextMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(text = value, color = RetinaPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1.4f))
    }
}

@Composable
private fun SectionHeader(title: String, trailing: @Composable (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.width(3.dp).height(14.dp).background(RetinaPalette.AccentTeal))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, color = RetinaPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

private fun severityColor(severity: Severity): Color = when (severity) {
    Severity.NONE -> RetinaPalette.Success
    Severity.MILD -> RetinaPalette.AccentTeal
    Severity.MODERATE -> RetinaPalette.Warning
    Severity.SEVERE -> RetinaPalette.Danger
    Severity.UNKNOWN -> RetinaPalette.TextMuted
}
