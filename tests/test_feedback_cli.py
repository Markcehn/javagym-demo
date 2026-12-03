"""Tests for `python -m storage feedback ...` and the result summary attached to feedback."""

from __future__ import annotations

from pathlib import Path

import pytest

from app.user_feedback import MAX_RESULT_CHARS, result_summary
from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult
from storage import DEFAULT_DATABASE_URL, database_url, get_store
from storage.cli import main, read_secrets


@pytest.fixture
def db_url(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> str:
    url = f"sqlite:///{tmp_path / 'feedback.db'}"
    monkeypatch.setenv("DATABASE_URL", url)
    return url


def test_url_order_env_then_secrets_then_sqlite(tmp_path: Path) -> None:
    secrets = tmp_path / "secrets.toml"
    assert database_url({}, read_secrets(secrets)) == DEFAULT_DATABASE_URL
    secrets.write_text('app_password = "x"\nDATABASE_URL = "sqlite:///from-secrets.db"\n')
    assert database_url({}, read_secrets(secrets)) == "sqlite:///from-secrets.db"
    env = {"DATABASE_URL": "sqlite:///env.db"}
    assert database_url(env, read_secrets(secrets)) == "sqlite:///env.db"


def test_list_and_resolve(db_url: str, tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    store = get_store(db_url)
    old = store.add_feedback("owner", "bug", "older", "ch01", "ch01-01", "int x;", "[运行] ok")
    store.add_feedback("owner", "suggestion", "newer", "ch02", None, None, None)

    assert main(["feedback", "list"]) == 0
    out = capsys.readouterr().out
    assert out.index("older") < out.index("newer")  # oldest first
    assert "int x;" in out and "ch02 讲解" in out

    reply = tmp_path / "reply.md"
    reply.write_text("原内容是对的：……\n")
    assert main(["feedback", "resolve", str(old), "--reply-file", str(reply)]) == 0
    assert main(["feedback", "list"]) == 0
    assert "older" not in capsys.readouterr().out
    assert store.list_feedback(status="resolved")[0].reply == "原内容是对的：……"
    assert main(["feedback", "list", "--all"]) == 0
    assert "原内容是对的" in capsys.readouterr().out


def test_resolve_errors(db_url: str) -> None:
    assert main(["feedback", "resolve", "42", "--reply", "x"]) == 1
    assert main(["feedback", "resolve", "42", "--reply", "  "]) == 2


def test_result_summary() -> None:
    assert result_summary(None) is None
    run = RunResult(RunStatus.SUCCESS, "程序正常结束", stdout="a\nb\n")
    assert result_summary(run) == "[运行] success: 程序正常结束\n--- stdout ---\na\nb"
    judged = JudgeResult(
        JudgeStatus.FAILED,
        "通过 1 / 2",
        tests_passed=1,
        tests_total=2,
        tests=(TestCaseResult("好的", True), TestCaseResult("坏的", False, "expected 3")),
    )
    text = result_summary(judged)
    assert text is not None
    assert "tests: 1/2" in text and "FAILED 坏的: expected 3" in text and "好的" not in text
    long = result_summary(RunResult(RunStatus.SUCCESS, "", stdout="x" * 10_000))
    assert long is not None and len(long) < MAX_RESULT_CHARS + 20 and long.endswith("（已截断）")


def test_tokens_list(db_url: str, capsys: pytest.CaptureFixture[str]) -> None:
    from datetime import UTC, datetime, timedelta

    get_store(db_url).create_login_token("abcdef0123456789", "owner", datetime.now(UTC) + timedelta(days=30))
    assert main(["tokens", "list"]) == 0
    captured = capsys.readouterr()
    assert "abcdef01  owner" in captured.out and "0123456789" not in captured.out
    assert "1 login token(s)" in captured.err
