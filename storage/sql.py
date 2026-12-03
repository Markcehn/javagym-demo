"""Store implementation on SQLAlchemy Core: SQLite in development, Postgres later."""

from __future__ import annotations

from datetime import UTC, datetime
from typing import Any

from sqlalchemy import (
    Column,
    Connection,
    DateTime,
    Integer,
    MetaData,
    Row,
    String,
    Table,
    Text,
    create_engine,
    delete,
    insert,
    select,
    update,
)
from sqlalchemy.engine import URL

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
    LoginToken,
)

PASSED = "passed"  # JudgeStatus.PASSED.value; storage does not import judge

metadata = MetaData()

progress = Table(
    "progress",
    metadata,
    Column("user_id", String, primary_key=True),
    Column("exercise_id", String, primary_key=True),
    Column("status", String, nullable=False),
    Column("attempts", Integer, nullable=False),
    Column("hints_unlocked", Integer, nullable=False),
    Column("first_solved_at", DateTime(timezone=True)),
    Column("last_code", Text),
    Column("draft_code", Text),
    Column("updated_at", DateTime(timezone=True), nullable=False),
)

attempts = Table(
    "attempts",
    metadata,
    Column("id", Integer, primary_key=True, autoincrement=True),
    Column("user_id", String, nullable=False),
    Column("exercise_id", String, nullable=False),
    Column("submitted_at", DateTime(timezone=True), nullable=False),
    Column("status", String, nullable=False),
    Column("tests_passed", Integer, nullable=False),
    Column("tests_total", Integer, nullable=False),
    Column("code", Text, nullable=False),
)

login_tokens = Table(
    "login_tokens",
    metadata,
    Column("token_hash", String, primary_key=True),
    Column("user_id", String, nullable=False),
    Column("created_at", DateTime(timezone=True), nullable=False),
    Column("expires_at", DateTime(timezone=True), nullable=False),
)

feedback = Table(
    "feedback",
    metadata,
    Column("id", Integer, primary_key=True, autoincrement=True),
    Column("user_id", String, nullable=False),
    Column("created_at", DateTime(timezone=True), nullable=False),
    Column("kind", String, nullable=False),
    Column("message", Text, nullable=False),
    Column("chapter", String),
    Column("exercise_id", String),
    Column("code", Text),
    Column("last_result", Text),
    Column("status", String, nullable=False),
    Column("reply", Text),
    Column("resolved_at", DateTime(timezone=True)),
)

last_results = Table(
    "last_results",
    metadata,
    Column("user_id", String, primary_key=True),
    Column("item_id", String, primary_key=True),
    Column("payload", Text, nullable=False),
    Column("updated_at", DateTime(timezone=True), nullable=False),
)


class SqlStore:
    def __init__(self, url: str | URL) -> None:
        # pre_ping: Neon closes idle connections when its compute scales to zero.
        self._engine = create_engine(url, pool_pre_ping=True)
        # Until the first schema change: create missing tables directly (see decisions D-10).
        metadata.create_all(self._engine)

    # --- progress -------------------------------------------------------

    def get_progress(self, user_id: str, exercise_id: str) -> ExerciseProgress:
        with self._engine.connect() as conn:
            return _to_progress(exercise_id, _progress_row(conn, user_id, exercise_id))

    def list_progress(self, user_id: str) -> dict[str, ExerciseProgress]:
        with self._engine.connect() as conn:
            rows = conn.execute(select(progress).where(progress.c.user_id == user_id))
            return {row.exercise_id: _to_progress(row.exercise_id, row) for row in rows}

    def record_attempt(
        self,
        user_id: str,
        exercise_id: str,
        code: str,
        status: str,
        tests_passed: int,
        tests_total: int,
    ) -> ExerciseProgress:
        now = _now()
        passed = status == PASSED
        with self._engine.begin() as conn:
            conn.execute(
                insert(attempts).values(
                    user_id=user_id,
                    exercise_id=exercise_id,
                    submitted_at=now,
                    status=status,
                    tests_passed=tests_passed,
                    tests_total=tests_total,
                    code=code,
                )
            )
            current = _to_progress(exercise_id, _progress_row(conn, user_id, exercise_id))
            # Once solved, an exercise stays solved even if a later attempt fails.
            solved = passed or current.status == SOLVED
            _upsert(
                conn,
                user_id,
                exercise_id,
                status=SOLVED if solved else ATTEMPTED,
                attempts=current.attempts + 1,
                first_solved_at=current.first_solved_at or (now if passed else None),
                last_code=code,
            )
            return _to_progress(exercise_id, _progress_row(conn, user_id, exercise_id))

    def unlock_next_hint(self, user_id: str, exercise_id: str) -> int:
        with self._engine.begin() as conn:
            current = _to_progress(exercise_id, _progress_row(conn, user_id, exercise_id))
            level = min(current.hints_unlocked + 1, MAX_HINTS)
            _upsert(conn, user_id, exercise_id, hints_unlocked=level)
            return level

    def save_draft(self, user_id: str, exercise_id: str, code: str) -> None:
        with self._engine.begin() as conn:
            _upsert(conn, user_id, exercise_id, draft_code=code)

    # --- login tokens ---------------------------------------------------

    def create_login_token(self, token_hash: str, user_id: str, expires_at: datetime) -> None:
        now = _now()
        with self._engine.begin() as conn:
            conn.execute(delete(login_tokens).where(login_tokens.c.expires_at <= now))
            conn.execute(
                insert(login_tokens).values(
                    token_hash=token_hash, user_id=user_id, created_at=now, expires_at=expires_at
                )
            )

    def find_login_token(self, token_hash: str) -> str | None:
        with self._engine.connect() as conn:
            row = conn.execute(
                select(login_tokens).where(login_tokens.c.token_hash == token_hash)
            ).first()
        if row is None or _as_utc(row.expires_at) <= _now():
            return None
        return row.user_id

    def delete_login_token(self, token_hash: str) -> None:
        with self._engine.begin() as conn:
            conn.execute(delete(login_tokens).where(login_tokens.c.token_hash == token_hash))

    def list_login_tokens(self) -> list[LoginToken]:
        with self._engine.connect() as conn:
            rows = conn.execute(select(login_tokens).order_by(login_tokens.c.created_at.desc()))
            return [
                LoginToken(
                    hash_prefix=row.token_hash[:8],
                    user_id=row.user_id,
                    created_at=_as_utc(row.created_at),
                    expires_at=_as_utc(row.expires_at),
                )
                for row in rows
            ]

    # --- feedback -------------------------------------------------------

    def add_feedback(
        self,
        user_id: str,
        kind: str,
        message: str,
        chapter: str | None,
        exercise_id: str | None,
        code: str | None,
        last_result: str | None,
    ) -> int:
        if kind not in FEEDBACK_KINDS:
            raise ValueError(f"unknown feedback kind: {kind!r}")
        with self._engine.begin() as conn:
            result = conn.execute(
                insert(feedback).values(
                    user_id=user_id,
                    created_at=_now(),
                    kind=kind,
                    message=message,
                    chapter=chapter,
                    exercise_id=exercise_id,
                    code=code,
                    last_result=last_result,
                    status=FEEDBACK_OPEN,
                )
            )
            return int(result.inserted_primary_key[0])

    def list_feedback(self, user_id: str | None = None, status: str | None = None) -> list[Feedback]:
        query = select(feedback).order_by(feedback.c.id.desc())
        if user_id is not None:
            query = query.where(feedback.c.user_id == user_id)
        if status is not None:
            query = query.where(feedback.c.status == status)
        with self._engine.connect() as conn:
            return [_to_feedback(row) for row in conn.execute(query)]

    def resolve_feedback(self, feedback_id: int, reply: str) -> None:
        with self._engine.begin() as conn:
            result = conn.execute(
                update(feedback)
                .where(feedback.c.id == feedback_id)
                .values(status=FEEDBACK_RESOLVED, reply=reply, resolved_at=_now())
            )
        if result.rowcount == 0:
            raise KeyError(f"no feedback with id {feedback_id}")

    # --- last results ---------------------------------------------------

    def save_last_result(self, user_id: str, item_id: str, payload: str) -> None:
        key = (last_results.c.user_id == user_id) & (last_results.c.item_id == item_id)
        with self._engine.begin() as conn:
            conn.execute(delete(last_results).where(key))
            conn.execute(
                insert(last_results).values(
                    user_id=user_id, item_id=item_id, payload=payload, updated_at=_now()
                )
            )

    def list_last_results(self, user_id: str) -> dict[str, str]:
        query = select(last_results.c.item_id, last_results.c.payload).where(
            last_results.c.user_id == user_id
        )
        with self._engine.connect() as conn:
            return {row.item_id: row.payload for row in conn.execute(query)}

    def clear_last_result(self, user_id: str, item_id: str) -> None:
        key = (last_results.c.user_id == user_id) & (last_results.c.item_id == item_id)
        with self._engine.begin() as conn:
            conn.execute(delete(last_results).where(key))


def _to_feedback(row: Row[Any]) -> Feedback:
    return Feedback(
        id=row.id,
        user_id=row.user_id,
        created_at=_as_utc(row.created_at),
        kind=row.kind,
        message=row.message,
        chapter=row.chapter,
        exercise_id=row.exercise_id,
        code=row.code,
        last_result=row.last_result,
        status=row.status,
        reply=row.reply,
        resolved_at=_as_utc(row.resolved_at) if row.resolved_at else None,
    )


def _progress_row(conn: Connection, user_id: str, exercise_id: str) -> Row[Any] | None:
    query = select(progress).where(
        progress.c.user_id == user_id, progress.c.exercise_id == exercise_id
    )
    return conn.execute(query).first()


def _upsert(conn: Connection, user_id: str, exercise_id: str, **values: Any) -> None:
    """Update the progress row, creating it first with defaults if it does not exist."""
    values["updated_at"] = _now()
    key = (progress.c.user_id == user_id) & (progress.c.exercise_id == exercise_id)
    if _progress_row(conn, user_id, exercise_id) is not None:
        conn.execute(update(progress).where(key).values(**values))
        return
    row = {"status": NOT_STARTED, "attempts": 0, "hints_unlocked": 0} | values
    conn.execute(insert(progress).values(user_id=user_id, exercise_id=exercise_id, **row))


def _to_progress(exercise_id: str, row: Row[Any] | None) -> ExerciseProgress:
    if row is None:
        return ExerciseProgress(exercise_id, NOT_STARTED, 0, 0, None, None, None)
    return ExerciseProgress(
        exercise_id=exercise_id,
        status=row.status,
        attempts=row.attempts,
        hints_unlocked=row.hints_unlocked,
        first_solved_at=_as_utc(row.first_solved_at) if row.first_solved_at else None,
        last_code=row.last_code,
        draft_code=row.draft_code,
    )


def _now() -> datetime:
    return datetime.now(UTC)


def _as_utc(value: datetime) -> datetime:
    # SQLite gives back naive datetimes; everything is stored in UTC.
    return value if value.tzinfo else value.replace(tzinfo=UTC)
