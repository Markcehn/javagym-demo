"""Tests for judge.process.run_limited."""

from __future__ import annotations

import sys
from pathlib import Path

import pytest

from judge.process import run_limited


def python(code: str) -> list[str]:
    return [sys.executable, "-c", code]


def test_output_beyond_read_limit_is_discarded(tmp_path: Path) -> None:
    outcome = run_limited(
        python("import sys; sys.stdout.write('x' * 100_000); sys.stderr.write('y' * 100_000)"),
        cwd=tmp_path,
        timeout=10,
        max_bytes=1_000,
    )

    assert outcome.returncode == 0
    assert outcome.stdout == "x" * 1_000 and outcome.stdout_truncated
    assert outcome.stderr == "y" * 1_000 and outcome.stderr_truncated


def test_output_within_limit_is_kept(tmp_path: Path) -> None:
    outcome = run_limited(python("print('hello')"), cwd=tmp_path, timeout=10, max_bytes=1_000)

    assert outcome.stdout == "hello\n"
    assert not outcome.stdout_truncated
    assert not outcome.timed_out


def test_timeout_kills_process(tmp_path: Path) -> None:
    outcome = run_limited(python("while True: pass"), cwd=tmp_path, timeout=1, max_bytes=1_000)

    assert outcome.timed_out
    assert outcome.returncode is None
    assert outcome.duration_ms < 5_000


def test_secrets_in_environment_do_not_reach_child(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    monkeypatch.setenv("DATABASE_URL", "postgresql://user:secret@host/db")
    monkeypatch.setenv("app_password", "do-not-leak")
    code = "import os; print(os.environ.get('DATABASE_URL'), os.environ.get('app_password'))"

    outcome = run_limited([sys.executable, "-c", code], cwd=tmp_path, timeout=10, max_bytes=1000)

    assert outcome.stdout.strip() == "None None"
