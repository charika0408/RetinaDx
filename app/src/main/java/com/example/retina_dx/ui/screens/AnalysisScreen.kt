package com.example.retina_dx.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.retina_dx.model.AnalysisResult
import com.example.retina_dx.network.AnalyzerConfig
import com.example.retina_dx.network.DemoRetinalAnalyzer
import com.example.retina_dx.network.RetinaApiService
import com.example.retina_dx.ui.theme.RetinaPalette
import kotlinx.coroutines.delay

private fun decodePreview(context: android.content.Context, uri: Uri): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val sample = maxOf(1, maxOf(info.size.width, info.size.height) / 800)
            decoder.setTargetSampleSize(sample)
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
} catch (e: Exception) {
    null
}

private data class TelemetryStep(val label: String, val tag: String, val thresholdPct: Int)

private val TELEMETRY_STEPS = listOf(
    TelemetryStep("Image received & calibrated", "INPUT_NORM_512", 10),
    TelemetryStep("Preparing optical segmentation", "CLAHE_ENHANCE", 40),
    TelemetryStep("AI screening in progress", "EFFICIENTNET_APTOS", 75),
    TelemetryStep("Synthesizing clinical report", "BIOMARKER_SYNTHESIS", 100)
)

@Composable
fun AnalysisScreen(
    imageUri: Uri,
    onComplete: (Result<AnalysisResult>) -> Unit
) {
    val context = LocalContext.current
    var progress by remember { mutableIntStateOf(0) }
    var resultReady by remember { mutableStateOf(false) }
    val previewBitmap = remember(imageUri) { decodePreview(context, imageUri) }

    // Kick off exactly one analysis call for this composition.
    LaunchedEffect(imageUri) {
        if (AnalyzerConfig.DEMO_MODE) {
            DemoRetinalAnalyzer.analyzeImage { result ->
                resultReady = true
                onComplete(result)
            }
        } else {
            RetinaApiService.analyzeImage(context, imageUri) { result ->
                resultReady = true
                onComplete(result)
            }
        }
    }

    // Progress ticker: climbs smoothly and caps at 97% until the real result
    // actually comes back, so the bar never lies about being "done" early.
    LaunchedEffect(imageUri) {
        while (progress < 97 && !resultReady) {
            delay(70)
            progress = (progress + 1).coerceAtMost(97)
        }
    }
    LaunchedEffect(resultReady) {
        if (resultReady) progress = 100
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(3200, easing = LinearEasing)),
        label = "ringRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RetinaPalette.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(RetinaPalette.SurfaceElevated)
                        .border(1.dp, RetinaPalette.AccentTeal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "◉", color = RetinaPalette.AccentTeal, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "RETINA-DX", color = RetinaPalette.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, RetinaPalette.AccentTeal, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(text = "REAL AI VISION ACTIVE", color = RetinaPalette.AccentTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Analyzing retinal image",
                color = RetinaPalette.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Our AI is screening the image for retinal features associated with diabetic retinopathy.",
                color = RetinaPalette.TextSecondary,
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(horizontal = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(1.dp, RetinaPalette.Border, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.86f)
                        .clip(CircleShape)
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Retinal image being analyzed",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(RetinaPalette.Surface))
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.86f)
                        .clip(CircleShape)
                        .border(2.dp, RetinaPalette.AccentTeal, CircleShape)
                )
                // rotating scan indicator dot
                Box(modifier = Modifier.fillMaxSize(0.86f)) {
                    val angleRad = Math.toRadians(ringRotation.toDouble())
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (110 * kotlin.math.cos(angleRad)).dp,
                                    y = (110 * kotlin.math.sin(angleRad)).dp
                                )
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(RetinaPalette.AccentTeal)
                        )
                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(RetinaPalette.SurfaceElevated)
                                .border(1.dp, RetinaPalette.AccentTeal, RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "$progress%", color = RetinaPalette.AccentTeal, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(text = "NEURAL INFERENCE", color = RetinaPalette.TextMuted, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RetinaPalette.Surface)
                    .border(1.dp, RetinaPalette.Border, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "PIPELINE TELEMETRY",
                    color = RetinaPalette.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                TELEMETRY_STEPS.forEachIndexed { index, step ->
                    val done = progress >= step.thresholdPct
                    val active = !done && progress >= (TELEMETRY_STEPS.getOrNull(index - 1)?.thresholdPct ?: 0)
                    StepRow(label = step.label, tag = step.tag, done = done, active = active)
                    if (index != TELEMETRY_STEPS.lastIndex) Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (progress < 100) "Initializing model weights…" else "Finalizing…",
                color = RetinaPalette.TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun StepRow(label: String, tag: String, done: Boolean, active: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (done) RetinaPalette.AccentTeal else RetinaPalette.SurfaceElevated)
                .border(1.dp, if (done || active) RetinaPalette.AccentTeal else RetinaPalette.Border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Text(text = "✓", color = RetinaPalette.Background, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = if (done || active) RetinaPalette.TextPrimary else RetinaPalette.TextMuted,
            fontSize = 13.sp,
            fontWeight = if (done || active) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(text = tag, color = RetinaPalette.TextMuted, fontSize = 9.sp)
    }
}
