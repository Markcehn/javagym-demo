"""Tests for the SQL store, each on its own temporary SQLite file."""

from __future__ import annotations

from datetime import UTC, datetime, timedelta
from pathlib import Path

import pytest

from storage import ATTEMPTED, NOT_STARTED, SOLVED, Store, get_store

USER = "owner"
EXERCISE = "ch01-01-coin-jar"


@pytest.fixture
def db_url(tmp_path: Path) -> str:
    return f"sqlite:///{tmp_path / 'nested' / 'progress.db'}"


@pytest.fixture
def store(db_url: str) -> Store:
    return get_store(db_url)


def test_unknown_exercise_is_not_started(store: Store) -> None:
    progress = store.get_progress(USER, EXERCISE)
    assert progress.status == NOT_STARTED
    assert progress.attempts == 0
    assert progress.hints_unlocked == 0
    assert progress.draft_code is None
    assert store.list_progress(USER) == {}


def test_attempts_accumulate(store: Store) -> None:
    store.record_attempt(USER, EXERCISE, "a", "failed", 1, 5)
    progress = store.record_attempt(USER, EXERCISE, "b", "compile_error", 0, 0)
    assert progress.attempts == 2
    assert progress.status == ATTEMPTED
    assert progress.last_code == "b"
    assert progress.first_solved_at is None


def test_solved_is_never_downgraded(store: Store) -> None:
    solved = store.record_attempt(USER, EXERCISE, "ok", "passed", 5, 5)
    later = store.record_attempt(USER, EXERCISE, "broken", "failed", 0, 5)
    assert later.status == SOLVED
    assert later.first_solved_at == solved.first_solved_at
    assert later.first_solved_at is not None and later.first_solved_at.tzinfo is not None


def test_hints_stop_at_three(store: Store) -> None:
    levels = [store.unlock_next_hint(USER, EXERCISE) for _ in range(5)]
    assert levels == [1, 2, 3, 3, 3]
    assert store.get_progress(USER, EXERCISE).status == NOT_STARTED


def test_draft_is_saved_and_kept_after_attempt(store: Store) -> None:
    store.save_draft(USER, EXERCISE, "draft 1")
    store.save_draft(USER, EXERCISE, "draft 2")
    store.record_attempt(USER, EXERCISE, "draft 2", "failed", 0, 5)
    assert store.get_progress(USER, EXERCISE).draft_code == "draft 2"


def test_data_survives_reopening(db_url: str) -> None:
    first = get_store(db_url)
    first.record_attempt(USER, EXERCISE, "ok", "passed", 5, 5)
    first.unlock_next_hint(USER, EXERCISE)
    first.save_draft(USER, EXERCISE, "draft")

    progress = get_store(db_url).list_progress(USER)[EXERCISE]
    assert (progress.status, progress.attempts, progress.hints_unlocked) == (SOLVED, 1, 1)
    assert progress.draft_code == "draft"


def test_users_are_separate(store: Store) -> None:
    store.record_attempt(USER, EXERCISE, "ok", "passed", 5, 5)
    assert store.get_progress("someone-else", EXERCISE).status == NOT_STARTED


def test_login_token_lifecycle(store: Store) -> None:
    future = datetime.now(UTC) + timedelta(days=1)
    store.create_login_token("hash-1", USER, future)
    assert store.find_login_token("hash-1") == USER
    assert store.find_login_token("unknown") is None
    store.delete_login_token("hash-1")
    assert store.find_login_token("hash-1") is None


def test_expired_login_token_is_rejected(store: Store) -> None:
    store.create_login_token("old", USER, datetime.now(UTC) - timedelta(seconds=1))
    assert store.find_login_token("old") is None


def test_plain_postgres_urls_use_psycopg3() -> None:
    from sqlalchemy.engine import make_url

    from storage import with_driver

    for raw in ("postgresql://u:p@host/db?sslmode=require", "postgres://u:p@host/db"):
        assert with_driver(make_url(raw)).drivername == "postgresql+psycopg"
    assert with_driver(make_url("sqlite:///x.db")).drivername == "sqlite"


def _add(store: Store, user: str = "owner", message: str = "typo") -> int:
    return store.add_feedback(user, "lesson_wrong", message, "ch01", None, None, None)


def test_feedback_lifecycle(store: Store) -> None:
    first = _add(store)
    second = store.add_feedback("owner", "bug", "crash", "ch01", "ch01-01", "code", "result")
    assert [f.id for f in store.list_feedback()] == [second, first]  # newest first
    store.resolve_feedback(first, "fixed")
    [done] = store.list_feedback(status="resolved")
    assert (done.id, done.reply, done.status) == (first, "fixed", "resolved")
    assert done.resolved_at is not None and done.resolved_at.tzinfo is not None
    [still_open] = store.list_feedback(status="open")
    assert (still_open.code, still_open.last_result, still_open.reply) == ("code", "result", None)


def test_feedback_filters_by_user_and_checks_input(store: Store) -> None:
    _add(store, "owner")
    _add(store, "someone-else")
    assert [f.user_id for f in store.list_feedback(user_id="owner")] == ["owner"]
    with pytest.raises(ValueError):
        store.add_feedback("owner", "nonsense", "x", None, None, None, None)
    with pytest.raises(KeyError):
        store.resolve_feedback(999, "reply")


def test_last_results_are_replaced_listed_and_cleared(db_url: str) -> None:
    store = get_store(db_url)
    store.save_last_result(USER, EXERCISE, "first")
    store.save_last_result(USER, EXERCISE, "second")
    store.save_last_result(USER, "example-ch01-1", "shown")
    store.save_last_result("someone-else", EXERCISE, "other")
    assert get_store(db_url).list_last_results(USER) == {
        EXERCISE: "second",
        "example-ch01-1": "shown",
    }
    store.clear_last_result(USER, EXERCISE)
    assert store.list_last_results(USER) == {"example-ch01-1": "shown"}
    assert store.list_last_results("someone-else") == {EXERCISE: "other"}
