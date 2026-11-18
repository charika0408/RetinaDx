package com.example.retina_dx.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.retina_dx.R
import com.example.retina_dx.ui.theme.RetinaPalette
import java.io.File
import java.io.FileOutputStream

/**
 * Decodes a gallery Uri into a downsampled Bitmap safely (avoids loading a
 * huge full-resolution image into memory and crashing on large photos).
 */
private fun decodeSampledBitmap(context: android.content.Context, uri: Uri, maxDimension: Int = 1024): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                val sample = maxOf(1, maxOf(width, height) / maxDimension)
                decoder.setTargetSampleSize(sample)
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            }
        }
    } catch (e: Exception) {
        null
    }
}

/**
 * The "quick sample" fundus thumbnails bundled in res/drawable are
 * procedurally generated placeholders (see backend/README for the note on
 * this) - not real patient photos. They exist purely so the demo flow works
 * end-to-end without needing a real gallery photo. Swap in real, properly
 * licensed sample fundus images before showing this to anyone clinically.
 */
private data class QuickSample(
    val drawableRes: Int,
    val title: String,
    val gradeLabel: String,
    val gradeColor: androidx.compose.ui.graphics.Color
)

private fun quickSamples() = listOf(
    QuickSample(R.drawable.sample_normal, "Normal Healthy Fundus", "GRADE 0", RetinaPalette.Success),
    QuickSample(R.drawable.sample_moderate_npdr, "Moderate NPDR Fundus", "GRADE 2 NPDR", RetinaPalette.Warning),
    QuickSample(R.drawable.sample_early_npdr, "Early NPDR Fundus", "GRADE 1 NPDR", RetinaPalette.AccentTeal)
)

/** Writes a drawable resource out to a cache file and returns a Uri for it,
 * so tapping a sample can flow through the exact same onAnalyze(Uri) path
 * as a real gallery pick. */
private fun sampleToTempUri(context: android.content.Context, sample: QuickSample): Uri? {
    return try {
        val bitmap = BitmapFactory.decodeResource(context.resources, sample.drawableRes)
        val file = File(context.cacheDir, "quick_sample_${sample.drawableRes}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        Uri.fromFile(file)
    } catch (e: Exception) {
        null
    }
}

@Composable
fun ImageSelectionScreen(
    onBack: () -> Unit,
    onAnalyze: (Uri) -> Unit
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = decodeSampledBitmap(context, uri)
            if (bitmap == null) {
                errorMessage = "This image could not be processed. Please select a valid retinal image."
            } else {
                selectedUri = uri
                previewBitmap = bitmap
                errorMessage = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetinaPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text("← BACK", color = RetinaPalette.AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, RetinaPalette.AccentTeal, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("REAL AI", color = RetinaPalette.AccentTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Retinal Screening",
            color = RetinaPalette.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Upload a retinal fundus image for AI-powered screening.",
            color = RetinaPalette.TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "QUICK HACKATHON SAMPLES",
                color = RetinaPalette.AccentTeal,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "One-tap fundus presets",
                color = RetinaPalette.TextMuted,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            quickSamples().forEach { sample ->
                SampleCard(
                    sample = sample,
                    onTap = {
                        val uri = sampleToTempUri(context, sample)
                        if (uri == null) {
                            errorMessage = "Could not load this sample image."
                        } else {
                            val bitmap = decodeSampledBitmap(context, uri)
                            selectedUri = uri
                            previewBitmap = bitmap
                            errorMessage = null
                        }
                    }
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Upload area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(RetinaPalette.Surface)
                .border(
                    width = 1.dp,
                    color = RetinaPalette.Border,
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            val currentBitmap = previewBitmap
            if (currentBitmap != null) {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "Selected retinal image preview",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(RetinaPalette.SurfaceElevated)
                            .border(1.dp, RetinaPalette.AccentTeal, RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⊕", color = RetinaPalette.AccentTeal, fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Select Retinal Image",
                        color = RetinaPalette.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select a high-resolution retinal fundus\nphotograph (.jpg, .png)",
                        color = RetinaPalette.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RetinaPalette.Border)
            ) {
                Text(text = "🖼  Open Gallery", color = RetinaPalette.AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.width(10.dp))
            OutlinedButton(
                onClick = {
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RetinaPalette.Border)
            ) {
                Text(text = "📷  Camera", color = RetinaPalette.AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "⚠  $msg", color = RetinaPalette.Danger, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RetinaPalette.SurfaceElevated)
                .padding(12.dp)
        ) {
            Text(text = "ⓘ", color = RetinaPalette.TextMuted, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "For best results, use a clear retinal fundus photograph. Standard selfies or external eye photos cannot be analyzed.",
                color = RetinaPalette.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        val hasImage = selectedUri != null
        Button(
            onClick = {
                val uri = selectedUri
                if (uri == null) {
                    errorMessage = "Please select a retinal image first."
                } else {
                    onAnalyze(uri)
                }
            },
            enabled = hasImage,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 28.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RetinaPalette.AccentTeal,
                contentColor = RetinaPalette.Background,
                disabledContainerColor = RetinaPalette.SurfaceElevated,
                disabledContentColor = RetinaPalette.TextMuted
            )
        ) {
            Text(text = if (hasImage) "ANALYZE IMAGE WITH AI  ⚡" else "ANALYZE IMAGE WITH AI  ⚡", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SampleCard(sample: QuickSample, onTap: () -> Unit) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(RetinaPalette.Surface)
            .border(1.dp, RetinaPalette.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onTap)
    ) {
        Image(
            painter = painterResource(id = sample.drawableRes),
            contentDescription = sample.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = sample.title,
                color = RetinaPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, sample.gradeColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(text = sample.gradeLabel, color = sample.gradeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
