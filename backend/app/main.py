from __future__ import annotations

import time
from dataclasses import asdict

from fastapi import FastAPI, File, HTTPException, UploadFile
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse

from app.analysis.pipeline import analyze_fundus_image
from app.config import settings
from app.store import audit_log

app = FastAPI(title="RETINA-DX Backend", version="2.4.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins,
    allow_methods=["*"],
    allow_headers=["*"],
)

ALLOWED_CONTENT_TYPES = {"image/jpeg", "image/jpg", "image/png", "image/webp"}


@app.get("/health")
def health():
    return {"status": "ok", "model": settings.model_name}


@app.post("/predict")
async def predict(file: UploadFile = File(...)):
    if file.content_type not in ALLOWED_CONTENT_TYPES:
        raise HTTPException(status_code=400, detail="Unsupported image type. Use JPEG, PNG, or WebP.")

    raw = await file.read()
    max_bytes = settings.max_upload_mb * 1024 * 1024
    if len(raw) > max_bytes:
        raise HTTPException(status_code=413, detail=f"Image exceeds {settings.max_upload_mb}MB limit.")
    if len(raw) == 0:
        raise HTTPException(status_code=400, detail="Empty file received.")

    try:
        result = analyze_fundus_image(raw)
    except Exception as exc:  # noqa: BLE001 - surface a clean error to the client
        raise HTTPException(
            status_code=422,
            detail="This image could not be processed. Please select a valid retinal fundus image.",
        ) from exc

    payload = asdict(result)
    audit_log.record(
        scan_id=result.scan_id,
        filename=file.filename or "unknown",
        risk_level=result.risk_level,
        dr_grade=result.dr_grade_label,
        confidence=result.confidence,
        image_quality=result.image_quality,
        timestamp=time.time(),
    )
    return JSONResponse(content=payload)


@app.get("/logs")
def get_logs(limit: int = 25):
    """Backs the 'LOGS' button on the results screen / 'AUDIT' on home."""
    return {"entries": audit_log.recent(limit)}
