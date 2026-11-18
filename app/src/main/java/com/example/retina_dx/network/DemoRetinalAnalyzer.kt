package com.example.retina_dx.network

import android.os.Handler
import android.os.Looper
import com.example.retina_dx.model.AnalysisResult
import com.example.retina_dx.model.Biomarker
import com.example.retina_dx.model.RiskLevel
import com.example.retina_dx.model.Severity
import kotlin.random.Random

/**
 * ============================================================
 *  DEMO / MOCK ANALYZER — NOT REAL AI ANALYSIS
 * ============================================================
 * Simulates a backend response for development / offline demo purposes
 * ONLY. It performs no image analysis whatsoever - shape matches the real
 * backend's /predict contract so the UI works identically either way.
 *
 * Used only when AnalyzerConfig.DEMO_MODE == true.
 * The real inference path is RetinaApiService, backed by /backend.
 */
object DemoRetinalAnalyzer {

    private val demoOutcomes = listOf(
        AnalysisResult(
            success = true,
            riskLevel = RiskLevel.LOW_RISK,
            drGradeIndex = 0,
            drGradeLabel = "Grade 0: No DR",
            confidence = 92.3,
            message = "No significant retinal abnormalities were detected in this screening.",
            scanId = "RDX-DEMO0001",
            vasculatureDensity = 41.2,
            imageQuality = 96,
            biomarkers = listOf(
                Biomarker("microaneurysms", "Microaneurysms", "None observed", Severity.NONE, 0, "Small, round, dark-red spots representing focal capillary wall outpouchings."),
                Biomarker("exudates", "Hard / Soft Exudates", "None observed", Severity.NONE, 0, "Bright yellow-white patches from lipid deposition or nerve-fiber layer infarcts."),
                Biomarker("hemorrhages", "Hemorrhages (Dot / Blot)", "None observed", Severity.NONE, 0, "Larger irregular dark-red lesions indicating deeper retinal bleeding."),
                Biomarker("macular_edema_risk", "Macular Edema Risk", "Low", Severity.NONE, 0, "Proxy risk based on lesion proximity to the macular region.")
            ),
            recommendation = listOf(
                "No significant signs detected - continue routine annual eye screening.",
                "This AI-powered retinal screening is not a medical diagnosis."
            ),
            heatmapBase64 = null,
            modelName = "RetinaDX-Demo/offline",
            processingMs = 0
        ),
        AnalysisResult(
            success = true,
            riskLevel = RiskLevel.POSSIBLE_SIGNS_DETECTED,
            drGradeIndex = 3,
            drGradeLabel = "Grade 3: Severe NPDR",
            confidence = 81.7,
            message = "The AI screening identified retinal features that may be associated with diabetic retinopathy.",
            scanId = "RDX-DEMO0002",
            vasculatureDensity = 61.8,
            imageQuality = 93,
            biomarkers = listOf(
                Biomarker("microaneurysms", "Microaneurysms", "Numerous detected", Severity.SEVERE, 14, "Small, round, dark-red spots representing focal capillary wall outpouchings."),
                Biomarker("exudates", "Hard / Soft Exudates", "Multiple observed", Severity.MODERATE, 6, "Bright yellow-white patches from lipid deposition or nerve-fiber layer infarcts."),
                Biomarker("hemorrhages", "Hemorrhages (Dot / Blot)", "Extensive", Severity.SEVERE, 11, "Larger irregular dark-red lesions indicating deeper retinal bleeding."),
                Biomarker("macular_edema_risk", "Macular Edema Risk", "Elevated", Severity.SEVERE, 0, "Proxy risk based on lesion proximity to the macular region.")
            ),
            recommendation = listOf(
                "Consider consulting a qualified ophthalmologist for professional evaluation.",
                "Consult a qualified ophthalmologist promptly for professional evaluation of these findings.",
                "Schedule regular diabetic eye examinations and follow-up as advised by an eye-care professional.",
                "Macular involvement may be present near the central retina, so timely specialist assessment is recommended.",
                "This AI-powered retinal screening is not a medical diagnosis."
            ),
            heatmapBase64 = null,
            modelName = "RetinaDX-Demo/offline",
            processingMs = 0
        )
    )

    fun analyzeImage(onResult: (Result<AnalysisResult>) -> Unit) {
        // Simulated processing delay so the loading screen has something to show.
        Handler(Looper.getMainLooper()).postDelayed({
            onResult(Result.success(demoOutcomes[Random.nextInt(demoOutcomes.size)]))
        }, 2200L)
    }
}
