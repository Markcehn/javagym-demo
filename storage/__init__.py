"""Progress, login-token, feedback and last-result storage. Must not depend on Streamlit.

Public API: get_store() -> Store; database_url() decides which database to use.
"""

from __future__ import annotations

import logging
import os
from collections.abc import Mapping
from pathlib import Path
from typing import Any

from sqlalchemy.engine import URL, make_url

from storage.models import (
    ATTEMPTED,
    FEEDBACK_KINDS,
    FEEDBACK_OPEN,
    FEEDBACK_RESOLVED,
    MAX_HINTS,
    NOT_STARTED,
    SOLVED,
    ExerciseProgress,
    Feedback,
    FeedbackStore,
    LoginToken,
    LoginTokenStore,
    ProgressStore,
    ResultStore,
    Store,
)
from storage.sql import SqlStore

PROJECT_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_DATABASE_URL = f"sqlite:///{PROJECT_ROOT / 'data' / 'progress.db'}"
DATABASE_URL_KEY = "DATABASE_URL"

logger = logging.getLogger(__name__)


def database_url(
    environ: Mapping[str, str] | None = None, secrets: Mapping[str, Any] | None = None
) -> str:
    """The one place that decides the database: environment variable, then secrets, then local SQLite.

    The app passes st.secrets, the command line passes the parsed .streamlit/secrets.toml.
    """
    for source in (os.environ if environ is None else environ, secrets or {}):
        value = source.get(DATABASE_URL_KEY)
        if isinstance(value, str) and value:
            return value
    logger.warning("DATABASE_URL is not set; using the local SQLite database")
    return DEFAULT_DATABASE_URL


def get_store(url: str | None = None) -> Store:
    parsed = with_driver(make_url(url or database_url()))
    if parsed.drivername.startswith("sqlite") and parsed.database not in (None, "", ":memory:"):
        Path(parsed.database).parent.mkdir(parents=True, exist_ok=True)
    return SqlStore(parsed)


def with_driver(url: URL) -> URL:
    """Use psycopg 3 for plain postgresql:// URLs (as Neon gives them); SQLAlchemy would pick psycopg2."""
    if url.drivername in ("postgresql", "postgres"):
        return url.set(drivername="postgresql+psycopg")
    return url


__all__ = [
    "ATTEMPTED",
    "FEEDBACK_KINDS",
    "FEEDBACK_OPEN",
    "FEEDBACK_RESOLVED",
    "MAX_HINTS",
    "NOT_STARTED",
    "SOLVED",
    "ExerciseProgress",
    "Feedback",
    "FeedbackStore",
    "LoginToken",
    "LoginTokenStore",
    "ProgressStore",
    "ResultStore",
    "Store",
    "database_url",
    "get_store",
]
