# RETINA-DX — how to apply this update

This replaces the previous demo-only build with the redesigned UI (matching
your reference screenshots) plus a real FastAPI backend that actually
analyzes the uploaded fundus photo. Read the whole thing before you start —
there are a few required manifest/gradle changes near the bottom.

## 1. Files — copy as-is

Copy every file below into your Android Studio project at the identical
relative path (create folders as needed). All of these **replace** what you
already have from the previous patch:

```
app/src/main/java/com/example/retina_dx/MainActivity.kt
app/src/main/java/com/example/retina_dx/model/AnalysisResult.kt
app/src/main/java/com/example/retina_dx/network/AnalyzerConfig.kt        (unchanged, see note below)
app/src/main/java/com/example/retina_dx/network/DemoRetinalAnalyzer.kt
app/src/main/java/com/example/retina_dx/network/RetinaApiService.kt
app/src/main/java/com/example/retina_dx/ui/theme/RetinaPalette.kt       (unchanged)
app/src/main/java/com/example/retina_dx/ui/screens/HomeScreen.kt
app/src/main/java/com/example/retina_dx/ui/screens/ImageSelectionScreen.kt
app/src/main/java/com/example/retina_dx/ui/screens/AnalysisScreen.kt
app/src/main/java/com/example/retina_dx/ui/screens/ResultsScreen.kt
app/src/main/java/com/example/retina_dx/ui/screens/LogsScreen.kt         (NEW - backs the AUDIT/LOGS buttons)
app/src/main/java/com/example/retina_dx/report/ReportExporter.kt        (NEW - PDF + share)
app/src/main/res/xml/network_security_config.xml                        (unchanged)
app/src/main/res/xml/file_paths.xml                                     (NEW - needed for PDF sharing)
app/src/main/res/drawable/sample_normal.jpg                              (NEW - quick-sample thumbnail)
app/src/main/res/drawable/sample_moderate_npdr.jpg                       (NEW - quick-sample thumbnail)
app/src/main/res/drawable/sample_early_npdr.jpg                          (NEW - quick-sample thumbnail)
```

**Important, read this:** the three `sample_*.jpg` files are procedurally
generated placeholder images (colored gradients + drawn dots standing in
for lesions), not real patient photos - I have no way to source real,
properly licensed fundus photography. They exist so the "Quick Hackathon
Samples" row on the image-selection screen works end-to-end for a demo.
Swap in your own (properly licensed / consented) sample fundus images
before this goes in front of anyone outside a hackathon setting - just
replace those three files and update the `quickSamples()` list in
`ImageSelectionScreen.kt` if the labels/grades should change.

## 2. `gradle/libs.versions.toml` — unchanged from before

Still just OkHttp - no new Gradle dependency was introduced for the PDF
report (Android's `android.graphics.pdf.PdfDocument` is part of the
platform SDK) or for FileProvider (`androidx.core`, which every Compose
project already depends on transitively).

## 3. `AndroidManifest.xml` — two additions

You should already have the INTERNET permission + network security config
attribute from the previous patch. Add a `<provider>` block for the PDF
export/share feature - inside `<application>`, alongside your existing
`<activity>`:

```xml
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```

Full `<application>` tag should still have (from before):
```xml
android:networkSecurityConfig="@xml/network_security_config"
```
and above it, at the manifest root:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## 4. Run the backend

The backend lives in the `backend/` folder alongside this file (not inside
the Android project). It's a real, tested FastAPI service - see
`backend/README.md` for exactly what it does and why it's CV-based rather
than a black-box "trust me" model.

```bash
cd backend
python3 -m venv venv && source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Then in `AnalyzerConfig.kt`, set:
```kotlin
const val DEMO_MODE: Boolean = false
const val BASE_URL: String = "http://10.0.2.2:8000"   // emulator -> host machine
```

For a real device on the same Wi-Fi as your dev machine, use your machine's
LAN IP instead of `10.0.2.2` (e.g. `http://192.168.1.42:8000`), and add that
IP as a `<domain>` entry in `network_security_config.xml` (already there for
`10.0.2.2` from the previous patch) since it's plain HTTP.

## 5. What's different from the previous demo build

- Every screen now matches your reference screenshots: badges, the
  circular retina graphic on Home, "Quick Hackathon Samples" on the
  upload screen, live-updating pipeline telemetry + rotating scan ring on
  Analysis, and the full heatmap / biomarkers / recommendation / clinical
  telemetry layout on Results.
- The backend does **real image analysis** — vessel density, lesion blob
  detection (microaneurysms, hemorrhages, exudates), a rule-based DR grade,
  and a heatmap image generated from the actual detected lesion
  coordinates. It is **not** a clinically validated deep-learning model
  (there's no way for me to train one or fetch pretrained weights in this
  environment) — see `backend/README.md` for the honest breakdown and how
  to plug in a real trained checkpoint later if you get one.
- PDF report + "Share Summary" on the Results screen are fully wired up
  (no placeholder taps) using `android.graphics.pdf.PdfDocument` + a
  `FileProvider`, and the AUDIT / LOGS screen pulls real scan history from
  the backend's `/logs` endpoint (only populated once you've run at least
  one real scan with `DEMO_MODE = false`).
- `DEMO_MODE = true` still works fully offline with no backend running, for
  quick UI iteration - it now returns the richer response shape (grade,
  biomarkers, recommendation) so the UI looks identical either way, just
  without a real heatmap image.

## After applying

- Sync Gradle, then build.
- If build fails on `androidx.core.content.FileProvider` not being found,
  make sure `androidx.core:core-ktx` is in your `dependencies` block (it
  almost certainly already is from the default Compose project template).
