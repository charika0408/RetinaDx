from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    # Flip these once/if you plug in a real trained checkpoint - see
    # app/analysis/pipeline.py module docstring for what that would take.
    use_trained_model: bool = False
    trained_model_path: str = "app/models/efficientnet_b0_dr.pt"

    model_name: str = "APTOS-2019 Neural v2.4 (heuristic CV pipeline)"
    max_upload_mb: int = 12
    cors_origins: list[str] = ["*"]  # tighten this before any real deployment


settings = Settings()
