"""Data types and interfaces of the storage layer (spec 4.6)."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from typing import Protocol

NOT_STARTED = "not_started"
ATTEMPTED = "attempted"
SOLVED = "solved"
MAX_HINTS = 3

# Feedback kinds; the UI shows Chinese labels for them.
FEEDBACK_KINDS = ("lesson_wrong", "lesson_unclear", "exercise_wrong", "bug", "suggestion")
FEEDBACK_OPEN = "open"
FEEDBACK_RESOLVED = "resolved"


@dataclass(frozen=True)
class ExerciseProgress:
    exercise_id: str
    status: str  # NOT_STARTED | ATTEMPTED | SOLVED
    attempts: int
    hints_unlocked: int  # 0..MAX_HINTS
    first_solved_at: datetime | None
    last_code: str | None  # code of the last judged submission
    draft_code: str | None  # what is in the editor, saved while typing


@dataclass(frozen=True)
class Feedback:
    id: int
    user_id: str
    created_at: datetime
    kind: str  # one of FEEDBACK_KINDS
    message: str
    chapter: str | None
    exercise_id: str | None  # None: feedback on a lesson
    code: str | None  # editor content when it was sent
    last_result: str | None  # text summary of the last run / verify result
    status: str  # FEEDBACK_OPEN | FEEDBACK_RESOLVED
    reply: str | None
    resolved_at: datetime | None


@dataclass(frozen=True)
class LoginToken:
    hash_prefix: str  # first characters of the stored hash, enough to tell tokens apart
    user_id: str
    created_at: datetime
    expires_at: datetime


class ProgressStore(Protocol):
    def get_progress(self, user_id: str, exercise_id: str) -> ExerciseProgress: ...

    def list_progress(self, user_id: str) -> dict[str, ExerciseProgress]: ...

    def record_attempt(
        self,
        user_id: str,
        exercise_id: str,
        code: str,
        status: str,
        tests_passed: int,
        tests_total: int,
    ) -> ExerciseProgress: ...

    def unlock_next_hint(self, user_id: str, exercise_id: str) -> int: ...

    def save_draft(self, user_id: str, exercise_id: str, code: str) -> None: ...


class LoginTokenStore(Protocol):
    """Remembered logins. Only a hash of each token is stored, never the token itself."""

    def create_login_token(self, token_hash: str, user_id: str, expires_at: datetime) -> None: ...

    def find_login_token(self, token_hash: str) -> str | None: ...  # user id, if still valid

    def delete_login_token(self, token_hash: str) -> None: ...

    def list_login_tokens(self) -> list[LoginToken]: ...  # newest first, for diagnosis


class FeedbackStore(Protocol):
    def add_feedback(
        self,
        user_id: str,
        kind: str,
        message: str,
        chapter: str | None,
        exercise_id: str | None,
        code: str | None,
        last_result: str | None,
    ) -> int: ...  # the new feedback id

    def list_feedback(
        self, user_id: str | None = None, status: str | None = None
    ) -> list[Feedback]: ...  # newest first; None = no filter

    def resolve_feedback(self, feedback_id: int, reply: str) -> None: ...


class ResultStore(Protocol):
    """The latest run / verify result of each exercise and lesson example, kept across reloads.

    The payload is opaque text written by the app (JSON); storage does not interpret it.
    """

    def save_last_result(self, user_id: str, item_id: str, payload: str) -> None: ...

    def list_last_results(self, user_id: str) -> dict[str, str]: ...  # item id -> payload

    def clear_last_result(self, user_id: str, item_id: str) -> None: ...


class Store(ProgressStore, LoginTokenStore, FeedbackStore, ResultStore, Protocol):
    """Everything the app needs from storage."""
