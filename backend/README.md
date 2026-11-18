# RETINA-DX Backend

A real FastAPI service that analyzes an uploaded retinal fundus photo and
returns a screening result matching the Android app's expected contract.

## Honest design note (read this first)

This is **not** a clinically validated deep-learning diagnostic model.
Building one properly needs a labeled training set (e.g. APTOS-2019) and
internet access to either train or download pretrained weights - neither
was available in the environment this was built in. So instead of faking a
black-box neural net, this backend does **real, deterministic image
processing** on every uploaded photo:

| What it reports          | How it's actually computed                                                        |
|---------------------------|-------------------------------------------------------------------------------------|
| Image quality              | Laplacian-variance sharpness + exposure + contrast + field-of-view coverage        |
| Vasculature density         | Frangi vesselness filter on the CLAHE-enhanced green channel                        |
| Microaneurysms / hemorrhages | Dark-blob detection via local-contrast difference-of-Gaussian + contour sizing    |
| Hard/soft exudates          | Bright, yellow-hued blob detection in LAB color space, optic-disc excluded          |
| Macular edema risk          | Proxy: exudates found within the central macular zone                              |
| DR grade (0-4)              | Rule-based score combining the lesion counts + edema flag against ICDR thresholds  |
| Heatmap                     | Rendered from the actual detected lesion coordinates (JET colormap, alpha-blended) |
| Confidence                  | Distance from the nearest grade-boundary + an image-quality penalty                |

Every one of these actually looks at the pixels you send it — it's not
random and it's not a lookup table — but it also isn't equivalent to a
trained CNN that's seen thousands of graded fundus photos. Treat outputs
as a heuristic screening aid, exactly like the "not a medical diagnosis"
disclaimer already baked into the API response and the app's UI.

## Plugging in a real trained model later

If you get a labeled dataset and train (or obtain) an EfficientNet-B0 (or
any other) checkpoint for DR grading:

1. Add a `torch`/`torchvision` inference path in
   `app/analysis/pipeline.py` (or a new module) that loads your checkpoint
   and returns `(grade_idx, confidence)`.
2. Wire `settings.use_trained_model` (see `app/config.py`) to switch
   `analyze_fundus_image()` to call that instead of the rule-based score.
3. Keep the CV-based biomarker breakdown (microaneurysms/exudates/
   hemorrhages/heatmap) running alongside it - a plain classifier only
   gives you one grade, not an itemized biomarker report, so the two are
   complementary rather than one replacing the other.

## Running it

```bash
python3 -m venv venv && source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Health check: `GET /health`
Predict: `POST /predict` (multipart, field name `file`)
Audit trail: `GET /logs?limit=25`

## Calibration note

The lesion-detection thresholds (blob size cutoffs, brightness percentiles,
severity bucket counts in `pipeline.py`) were tuned against small synthetic
test images, not a real fundus dataset. If you run this against real
photos and it over- or under-detects, the constants to adjust are:

- `_detect_dark_lesions` — Otsu threshold + `area <= 12` / `area <= 400`
  size cutoffs separating microaneurysms from hemorrhages
- `_detect_bright_lesions` — the 92nd/85th percentile thresholds for
  brightness/yellow-ness
- `_severity_bucket` — the `(0, 2, 6, 15)` count thresholds for
  none/mild/moderate/severe
- the `score` weights in `analyze_fundus_image` that map lesion counts to
  an ICDR grade

None of this requires retraining anything - they're plain constants.
