package com.example.retina_dx

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.retina_dx.model.AnalysisResult
import com.example.retina_dx.ui.screens.AnalysisScreen
import com.example.retina_dx.ui.screens.HomeScreen
import com.example.retina_dx.ui.screens.ImageSelectionScreen
import com.example.retina_dx.ui.screens.LogsScreen
import com.example.retina_dx.ui.screens.ResultsScreen

/**
 * Screen states for RETINA-DX.
 *
 * Deliberately NOT using Navigation-Compose or a ViewModel: with only five
 * linear-ish screens, a simple state enum hoisted here is simpler, easier to
 * follow, and keeps the dependency list unchanged.
 */
private enum class Screen { HOME, SELECT_IMAGE, ANALYZING, RESULTS, LOGS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // If your project's generated theme wrapper (e.g. Retina_dxTheme)
            // sets a light color scheme by default, you can wrap this call in
            // it, but every screen already sets its own explicit dark colors,
            // so it will look correct either way.
            RetinaDxApp()
        }
    }
}

@Composable
private fun RetinaDxApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var previousScreen by remember { mutableStateOf(Screen.HOME) } // where LOGS was opened from
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var analysisResult by remember { mutableStateOf<AnalysisResult?>(null) }
    var analysisError by remember { mutableStateOf<String?>(null) }

    fun openLogs(from: Screen) {
        previousScreen = from
        screen = Screen.LOGS
    }

    when (screen) {
        Screen.HOME -> HomeScreen(
            onStartScreening = { screen = Screen.SELECT_IMAGE },
            onOpenAudit = { openLogs(Screen.HOME) }
        )

        Screen.SELECT_IMAGE -> ImageSelectionScreen(
            onBack = { screen = Screen.HOME },
            onAnalyze = { uri ->
                selectedImageUri = uri
                analysisResult = null
                analysisError = null
                screen = Screen.ANALYZING
            }
        )

        Screen.ANALYZING -> {
            val uri = selectedImageUri
            if (uri == null) {
                // Safety net: shouldn't happen, but avoid a crash if it does.
                screen = Screen.SELECT_IMAGE
            } else {
                AnalysisScreen(
                    imageUri = uri,
                    onComplete = { result ->
                        result.fold(
                            onSuccess = { analysisResult = it },
                            onFailure = { throwable ->
                                analysisError = throwable.message
                                    ?: "Analysis could not be completed. Please try again."
                            }
                        )
                        screen = Screen.RESULTS
                    }
                )
            }
        }

        Screen.RESULTS -> ResultsScreen(
            result = analysisResult,
            errorMessage = analysisError,
            onScanAnother = {
                selectedImageUri = null
                analysisResult = null
                analysisError = null
                screen = Screen.SELECT_IMAGE
            },
            onHome = { screen = Screen.HOME },
            onOpenLogs = { openLogs(Screen.RESULTS) }
        )

        Screen.LOGS -> LogsScreen(
            onBack = { screen = previousScreen }
        )
    }
}
