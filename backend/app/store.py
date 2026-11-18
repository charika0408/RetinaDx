"""
In-memory audit trail of scans, for the app's AUDIT / LOGS screens.

This resets whenever the server restarts. If you need it to persist across
restarts, swap the list below for a SQLite table (a few lines with sqlite3
or SQLModel) - kept in-memory here to stay dependency-light for a hackathon
build.
"""
from __future__ import annotations

from collections import deque
from dataclasses import dataclass, asdict


@dataclass
class LogEntry:
    scan_id: str
    filename: str
    risk_level: str
    dr_grade: str
    confidence: float
    image_quality: int
    timestamp: float


class AuditLog:
    def __init__(self, max_entries: int = 500):
        self._entries: deque[LogEntry] = deque(maxlen=max_entries)

    def record(self, **kwargs) -> None:
        self._entries.appendleft(LogEntry(**kwargs))

    def recent(self, limit: int = 25) -> list[dict]:
        return [asdict(e) for e in list(self._entries)[:limit]]


audit_log = AuditLog()
