package com.example.retina_dx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.retina_dx.ui.theme.RetinaPalette

/**
 * No Icons.Filled.* used here on purpose: recent Compose Material3 versions no
 * longer pull in material-icons-core transitively, and adding that dependency
 * just for a handful of glyphs isn't worth it. Plain text/shapes + unicode
 * glyphs keep the dependency footprint at just OkHttp.
 */
@Composable
fun HomeScreen(
    onStartScreening: () -> Unit,
    onOpenAudit: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RetinaPalette.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 32.dp)
        ) {
            TopBar(onOpenAudit = onOpenAudit)

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "AI-powered retinal screening",
                color = RetinaPalette.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Advanced retinal image analysis for intelligent health screening.",
                color = RetinaPalette.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            RetinaScanGraphic()

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onStartScreening,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RetinaPalette.AccentTeal,
                    contentColor = RetinaPalette.Background
                )
            ) {
                Text(
                    text = "START SCREENING",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "→", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoStatsRow()

            Spacer(modifier = Modifier.height(32.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .background(RetinaPalette.AccentTeal)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EXPANDING THE VISION",
                    color = RetinaPalette.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Next-generation ophthalmic diagnostic pipelines currently under clinical development.",
                color = RetinaPalette.TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            ComingSoonCard(
                category = "OPTIC NERVE",
                title = "Glaucoma Screening",
                description = "Deep cup-to-disc ratio (CDR) segmentation with neuroretinal rim loss prediction."
            )
            Spacer(modifier = Modifier.height(12.dp))
            ComingSoonCard(
                category = "MACULAR DEGENERATION",
                title = "AMD Screening",
                description = "Automated drusen classification and geographic atrophy biomarker mapping."
            )
            Spacer(modifier = Modifier.height(12.dp))
            ComingSoonCard(
                category = "VASCULAR MORPHOLOGY",
                title = "Hypertensive Retinopathy",
                description = "Arteriolar-to-venular ratio (AVR) calculation and vascular caliber index tracking."
            )

            Spacer(modifier = Modifier.height(20.dp))

            ResearchNotice()
        }
    }
}

@Composable
private fun TopBar(onOpenAudit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(RetinaPalette.SurfaceElevated)
                .border(1.dp, RetinaPalette.AccentTeal, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "◉", color = RetinaPalette.AccentTeal, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "RETINA-DX",
            color = RetinaPalette.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Pill(text = "AI v2.4", color = RetinaPalette.TextSecondary, border = RetinaPalette.Border)
        Spacer(modifier = Modifier.width(6.dp))
        Pill(text = "● REAL AI", color = RetinaPalette.AccentTeal, border = RetinaPalette.AccentTeal)
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(RetinaPalette.SurfaceElevated)
                .border(1.dp, RetinaPalette.Border, RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenAudit)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(text = "⏱ AUDIT", color = RetinaPalette.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Pill(text: String, color: Color, border: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp)
    }
}

@Composable
private fun RetinaScanGraphic() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer dashed ring look: approximate with a bordered box (true dashed
        // stroke needs a custom Canvas; kept simple/robust here).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(1.dp, RetinaPalette.Border, CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxSize(0.82f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFB33327), Color(0xFF7A1F1C), RetinaPalette.Background)
                    )
                )
                .border(2.dp, RetinaPalette.AccentTeal.copy(alpha = 0.7f), CircleShape)
        )
        // corner scan markers
        listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd).forEach { align ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = align) {
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(RetinaPalette.AccentTeal.copy(alpha = 0.7f))
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(RetinaPalette.SurfaceElevated)
                .border(1.dp, RetinaPalette.AccentTeal, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(text = "MACULA · FOVEA", color = RetinaPalette.AccentTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(RetinaPalette.SurfaceElevated)
                    .border(1.dp, RetinaPalette.Border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "FOVEA ALIGN: OPTIMAL", color = RetinaPalette.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InfoStatsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RetinaPalette.Surface)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp)
    ) {
        StatChip(modifier = Modifier.weight(1f), label = "DATASET", value = "APTOS 2019")
        VDivider()
        StatChip(modifier = Modifier.weight(1f), label = "MODEL", value = "EfficientNet-B0")
        VDivider()
        StatChip(modifier = Modifier.weight(1f), label = "FOCUS", value = "Diabetic\nRetinopathy")
    }
}

@Composable
private fun VDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(RetinaPalette.Border)
    )
}

@Composable
private fun StatChip(modifier: Modifier = Modifier, label: String, value: String) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = RetinaPalette.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = RetinaPalette.AccentTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ComingSoonCard(category: String, title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RetinaPalette.Surface)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = category,
                color = RetinaPalette.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(RetinaPalette.Warning.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = "COMING SOON", color = RetinaPalette.Warning, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = title, color = RetinaPalette.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = description, color = RetinaPalette.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "🔒 In Clinical Research Pipeline", color = RetinaPalette.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun ResearchNotice() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(RetinaPalette.SurfaceElevated)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "RESEARCH PROTOTYPE NOTICE",
            color = RetinaPalette.TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "RETINA-DX is an AI-powered research prototype and does not provide a medical diagnosis. Professional medical evaluation is recommended.",
            color = RetinaPalette.TextSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
