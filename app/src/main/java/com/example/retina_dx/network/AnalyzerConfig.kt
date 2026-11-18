package com.example.retina_dx.network

/**
 * Single switch that controls whether the app calls the real FastAPI backend
 * or uses the local DemoRetinalAnalyzer for development / hackathon demos.
 *
 * IMPORTANT: DEMO_MODE results are NOT real AI analysis. See DemoRetinalAnalyzer.
 */
object AnalyzerConfig {

    // Flip this to false once the real backend is deployed and reachable.
    const val DEMO_MODE: Boolean = true

    // 10.0.2.2 is the Android emulator's alias for the host machine's localhost.
    // Replace with your deployed backend URL for real devices / production.
    const val BASE_URL: String = "http://10.0.2.2:8000"
}
