package com.example.retina_dx.network

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.retina_dx.model.AnalysisResult
import com.example.retina_dx.model.Biomarker
import com.example.retina_dx.model.RiskLevel
import com.example.retina_dx.model.ScanLogEntry
import com.example.retina_dx.model.Severity
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Talks to the real FastAPI backend (see /backend in the project root).
 *
 * POST {BASE_URL}/predict  (multipart/form-data, field name "file")
 * GET  {BASE_URL}/logs     (recent audit-trail entries)
 *
 * Only used when AnalyzerConfig.DEMO_MODE == false.
 */
object RetinaApiService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS) // CV pipeline can take a couple seconds on a big image
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * @param onResult always invoked on the main thread.
     */
    fun analyzeImage(
        context: Context,
        imageUri: Uri,
        onResult: (Result<AnalysisResult>) -> Unit
    ) {
        val imageBytes = try {
            context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
        } catch (e: IOException) {
            null
        }

        if (imageBytes == null) {
            onResult(Result.failure(IOException("This image could not be processed. Please select a valid retinal image.")))
            return
        }

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "retina_image.jpg",
                imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            )
            .build()

        val request = Request.Builder()
            .url("${AnalyzerConfig.BASE_URL}/predict")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                postToMain { onResult(Result.failure(e)) }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        val detail = try {
                            resp.body?.string()?.let { JSONObject(it).optString("detail") }
                        } catch (e: Exception) {
                            null
                        }
                        postToMain {
                            onResult(Result.failure(IOException(detail ?: "Analysis could not be completed. Please try again.")))
                        }
                        return
                    }
                    val bodyString = try {
                        resp.body?.string()
                    } catch (e: IOException) {
                        null
                    }
                    if (bodyString == null) {
                        postToMain {
                            onResult(Result.failure(IOException("Analysis could not be completed. Please try again.")))
                        }
                        return
                    }
                    val parsed = parseResponse(bodyString)
                    postToMain { onResult(parsed) }
                }
            }
        })
    }

    /** Backs the Logs / Audit screen. Always invoked on the main thread. */
    fun fetchLogs(onResult: (Result<List<ScanLogEntry>>) -> Unit) {
        val request = Request.Builder()
            .url("${AnalyzerConfig.BASE_URL}/logs")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                postToMain { onResult(Result.failure(e)) }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        postToMain { onResult(Result.failure(IOException("Could not load logs."))) }
                        return
                    }
                    val bodyString = resp.body?.string()
                    if (bodyString == null) {
                        postToMain { onResult(Result.failure(IOException("Could not load logs."))) }
                        return
                    }
                    val parsed = try {
                        val entriesJson = JSONObject(bodyString).getJSONArray("entries")
                        Result.success(parseLogEntries(entriesJson))
                    } catch (e: JSONException) {
                        Result.failure(e)
                    }
                    postToMain { onResult(parsed) }
                }
            }
        })
    }

    private fun parseLogEntries(arr: JSONArray): List<ScanLogEntry> {
        val list = mutableListOf<ScanLogEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                ScanLogEntry(
                    scanId = obj.optString("scan_id"),
                    filename = obj.optString("filename"),
                    riskLevel = RiskLevel.fromApiString(obj.optString("risk_level")),
                    drGrade = obj.optString("dr_grade"),
                    confidence = obj.optDouble("confidence", 0.0),
                    imageQuality = obj.optInt("image_quality", 0),
                    timestamp = (obj.optDouble("timestamp", 0.0) * 1000).toLong()
                )
            )
        }
        return list
    }

    private fun parseResponse(json: String): Result<AnalysisResult> {
        return try {
            val obj = JSONObject(json)
            val biomarkers = mutableListOf<Biomarker>()
            val biomarkersJson = obj.optJSONArray("biomarkers")
            if (biomarkersJson != null) {
                for (i in 0 until biomarkersJson.length()) {
                    val b = biomarkersJson.getJSONObject(i)
                    biomarkers.add(
                        Biomarker(
                            key = b.optString("key"),
                            label = b.optString("label"),
                            status = b.optString("status"),
                            severity = Severity.fromApiString(b.optString("severity")),
                            count = b.optInt("count", 0),
                            description = b.optString("description")
                        )
                    )
                }
            }

            val recommendation = mutableListOf<String>()
            val recJson = obj.optJSONArray("recommendation")
            if (recJson != null) {
                for (i in 0 until recJson.length()) {
                    recommendation.add(recJson.getString(i))
                }
            }

            val result = AnalysisResult(
                success = obj.optBoolean("success", false),
                riskLevel = RiskLevel.fromApiString(obj.optString("risk_level", "")),
                drGradeIndex = obj.optInt("dr_grade_index", 0),
                drGradeLabel = obj.optString("dr_grade_label", "Result unavailable"),
                confidence = if (obj.has("confidence") && !obj.isNull("confidence")) obj.optDouble("confidence") else null,
                message = obj.optString("message", ""),
                scanId = obj.optString("scan_id", "—"),
                vasculatureDensity = if (obj.has("vasculature_density") && !obj.isNull("vasculature_density")) obj.optDouble("vasculature_density") else null,
                imageQuality = if (obj.has("image_quality") && !obj.isNull("image_quality")) obj.optInt("image_quality") else null,
                biomarkers = biomarkers,
                recommendation = recommendation,
                heatmapBase64 = if (obj.isNull("heatmap_base64")) null else obj.optString("heatmap_base64"),
                modelName = obj.optString("model_name", "RETINA-DX"),
                processingMs = if (obj.has("processing_ms")) obj.optInt("processing_ms") else null
            )
            Result.success(result)
        } catch (e: JSONException) {
            Result.failure(e)
        }
    }

    private fun postToMain(action: () -> Unit) {
        Handler(Looper.getMainLooper()).post(action)
    }
}
