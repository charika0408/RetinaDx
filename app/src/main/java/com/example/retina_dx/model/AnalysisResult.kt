package com.example.retina_dx.model

/**
 * Screening outcome shown to the user.
 *
 * Mirrors the backend's /predict response (see backend/app/analysis/pipeline.py
 * AnalysisOutput). The backend is a real CV-based analysis pipeline - not a
 * clinically validated diagnostic model - so this stays framed as a screening
 * aid throughout the UI, never as a diagnosis.
 */
data class AnalysisResult(
    val success: Boolean,
    val riskLevel: RiskLevel,
    val drGradeIndex: Int,
    val drGradeLabel: String,
    val confidence: Double?,
    val message: String,
    val scanId: String,
    val vasculatureDensity: Double?,
    val imageQuality: Int?,
    val biomarkers: List<Biomarker>,
    val recommendation: List<String>,
    val heatmapBase64: String?,
    val modelName: String,
    val processingMs: Int?
)

data class Biomarker(
    val key: String,
    val label: String,
    val status: String,
    val severity: Severity,
    val count: Int,
    val description: String
)

enum class Severity {
    NONE, MILD, MODERATE, SEVERE, UNKNOWN;

    companion object {
        fun fromApiString(value: String): Severity = when (value.lowercase()) {
            "none" -> NONE
            "mild" -> MILD
            "moderate" -> MODERATE
            "severe" -> SEVERE
            else -> UNKNOWN
        }
    }
}

enum class RiskLevel {
    LOW_RISK,
    POSSIBLE_SIGNS_DETECTED,
    UNKNOWN;

    companion object {
        fun fromApiString(value: String): RiskLevel = when (value) {
            "low_risk" -> LOW_RISK
            "possible_signs_detected" -> POSSIBLE_SIGNS_DETECTED
            else -> UNKNOWN
        }
    }
}

/** A single row shown in the Audit / Logs screen. */
data class ScanLogEntry(
    val scanId: String,
    val filename: String,
    val riskLevel: RiskLevel,
    val drGrade: String,
    val confidence: Double,
    val imageQuality: Int,
    val timestamp: Long
)
