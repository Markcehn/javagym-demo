"""Tests for judge.run_program: compile and run main, no tests."""

from __future__ import annotations

import dataclasses
import time
from pathlib import Path

import pytest

from judge import JudgeConfig, RunStatus, load_config, run_program


def program(main_body: str, extra: str = "") -> str:
    return (
        "public class Solution {\n"
        f"{extra}\n"
        "    public static void main(String[] args) {\n"
        f"{main_body}\n"
        "    }\n"
        "}\n"
    )


@pytest.fixture
def config(tmp_path: Path) -> JudgeConfig:
    cfg = dataclasses.replace(load_config(), work_root=tmp_path, run_timeout=2.0)
    return cfg


def test_prints_output(config: JudgeConfig, tmp_path: Path) -> None:
    result = run_program(program('System.out.println("你好 " + (2 + 3));'), config=config)
    assert result.status is RunStatus.SUCCESS, result
    assert result.stdout.strip() == "你好 5"
    assert list(tmp_path.iterdir()) == [], "temp directory was not removed"


def test_without_main_is_no_main(config: JudgeConfig) -> None:
    code = "public class Solution {\n    static int f() { return 1; }\n}\n"
    result = run_program(code, config=config)
    assert result.status is RunStatus.NO_MAIN, result


def test_syntax_error_is_compile_error(config: JudgeConfig) -> None:
    result = run_program(program("int x = 1"), config=config)
    assert result.status is RunStatus.COMPILE_ERROR
    assert "Solution.java:4: error" in result.compile_output


def test_exception_is_runtime_error_with_line(config: JudgeConfig) -> None:
    result = run_program(program("int zero = 0;\n        System.out.println(1 / zero);"), config=config)
    assert result.status is RunStatus.RUNTIME_ERROR, result
    assert "ArithmeticException" in result.stderr
    assert "(Solution.java:5)" in result.stderr


def test_reading_stdin_fails_instead_of_hanging(config: JudgeConfig) -> None:
    body = "java.util.Scanner in = new java.util.Scanner(System.in);\n        in.nextInt();"
    result = run_program(program(body), config=config)
    assert result.status is RunStatus.RUNTIME_ERROR
    assert "NoSuchElementException" in result.stderr


def test_infinite_loop_times_out(config: JudgeConfig) -> None:
    started = time.monotonic()
    result = run_program(program("while (true) { }"), config=config)
    assert result.status is RunStatus.TIMEOUT
    assert time.monotonic() - started < config.run_timeout + 10


def test_compile_only_does_not_run(config: JudgeConfig) -> None:
    result = run_program(program("while (true) { }"), compile_only=True, config=config)
    assert result.status is RunStatus.SUCCESS
    assert result.stdout == ""


def test_compile_only_reports_errors(config: JudgeConfig) -> None:
    result = run_program(program("int x = 1"), compile_only=True, config=config)
    assert result.status is RunStatus.COMPILE_ERROR
    assert "Solution.java:4: error" in result.compile_output


def test_os_error_message_hides_server_paths(monkeypatch: pytest.MonkeyPatch) -> None:
    import judge.program

    def fail(*args: object, **kwargs: object) -> None:
        raise OSError("/srv/secret/path is not writable")

    monkeypatch.setattr(judge.program, "_execute", fail)
    result = run_program("class Solution {}")

    assert result.status is RunStatus.INTERNAL_ERROR
    assert "/" not in result.message
