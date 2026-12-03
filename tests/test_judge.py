"""Tests for judge.run_submission against the sample exercise."""

from __future__ import annotations

import dataclasses
import shutil
import time
from pathlib import Path

import pytest

import catalog
import judge.runner
from judge import JudgeConfig, JudgeStatus, load_config, run_submission
from judge.report import ReportError, parse_report

EXERCISE = "ch01-01-coin-jar"

SIGNATURE = "public static int totalJiao(int yuan, int wuJiao, int yiJiao)"


def submission(body: str, signature: str = SIGNATURE) -> str:
    return f"public class Solution {{\n    {signature} {{\n{body}\n    }}\n}}\n"


@pytest.fixture
def config(tmp_path: Path) -> JudgeConfig:
    """Default limits, but temp dirs are created under tmp_path so cleanup can be checked."""
    cfg = dataclasses.replace(load_config(), work_root=tmp_path)
    assert cfg.junit_jar is not None and cfg.junit_jar.is_file(), "see vendor/README.md"
    return cfg


def assert_cleaned_up(work_root: Path) -> None:
    assert list(work_root.iterdir()) == [], "temp directory was not removed"
    assert processes_mentioning(str(work_root)) == [], "judge process still running"


def processes_mentioning(text: str) -> list[int]:
    found = []
    for proc in Path("/proc").iterdir():
        if not proc.name.isdigit():
            continue
        try:
            cmdline = (proc / "cmdline").read_bytes()
        except OSError:
            continue  # process exited or is not ours
        if text.encode() in cmdline:
            found.append(int(proc.name))
    return found


def reference_solution() -> str:
    path = catalog.get_exercise(EXERCISE).path / catalog.SOLUTION_FILE
    return path.read_text(encoding="utf-8")


def test_reference_solution_passes(config: JudgeConfig) -> None:
    result = run_submission(EXERCISE, reference_solution(), config=config)

    assert result.status is JudgeStatus.PASSED, result
    assert result.tests_total >= 4
    assert result.tests_passed == result.tests_total
    assert all(t.passed for t in result.tests)
    assert {t.method for t in result.tests} == {"example", "empty", "onlyYiJiao", "mixed", "maximum"}
    assert_cleaned_up(config.work_root)


def test_starter_fails_without_compile_error(config: JudgeConfig) -> None:
    starter = catalog.get_exercise(EXERCISE).starter_code
    result = run_submission(EXERCISE, starter, config=config)

    assert result.status is JudgeStatus.FAILED, result
    assert result.tests_passed < result.tests_total
    failed = [t for t in result.tests if not t.passed]
    assert failed and all(t.message for t in failed)
    # Chinese @DisplayName is used as the test name
    assert any("空存钱罐" == t.name for t in result.tests)


def test_infinite_loop_times_out_and_is_killed(config: JudgeConfig) -> None:
    code = submission("        while (true) { }")
    started = time.monotonic()
    result = run_submission(EXERCISE, code, config=config)
    elapsed = time.monotonic() - started

    assert result.status is JudgeStatus.TIMEOUT, result
    # run limit plus two javac calls (about 1 s each on a shared server)
    assert config.run_timeout <= elapsed < config.run_timeout + 10
    assert_cleaned_up(config.work_root)


def test_output_flood_is_truncated(config: JudgeConfig) -> None:
    fast = dataclasses.replace(config, run_timeout=5.0)  # long enough to start printing on a loaded server
    code = submission('        while (true) { System.out.println("xxxxxxxxxxxxxxxxxxxx"); }')
    result = run_submission(EXERCISE, code, config=fast)

    assert result.status is JudgeStatus.TIMEOUT, result.message
    assert "已截断" in result.stdout
    assert len(result.stdout) <= fast.max_output_chars + 50
    assert_cleaned_up(fast.work_root)


def test_syntax_error_is_compile_error(config: JudgeConfig) -> None:
    code = submission("        return yuan * 10 + wuJiao * 5 + yiJiao")  # missing ';'
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.COMPILE_ERROR
    assert "Solution.java:3" in result.compile_output
    assert str(config.work_root) not in result.compile_output  # temp path hidden
    assert result.tests_total == 0
    assert_cleaned_up(config.work_root)


def test_wrong_method_name_is_signature_error(config: JudgeConfig) -> None:
    code = submission("        return 0;", signature="public static int total(int a, int b, int c)")
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.SIGNATURE_ERROR
    assert "totalJiao" in result.compile_output


def test_runtime_exception_reports_type_and_line(config: JudgeConfig) -> None:
    code = submission("        int zero = 0;\n        return yuan / zero;")
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.FAILED
    messages = [t.message or "" for t in result.tests]
    assert all("ArithmeticException" in m for m in messages)
    assert all("第 4 行" in m for m in messages)


def test_user_output_is_kept_without_junit_summary(config: JudgeConfig) -> None:
    code = submission('        System.out.println("调试：" + yuan);\n        return 0;')
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.FAILED
    assert "调试：2" in result.stdout
    assert "Test run finished" not in result.stdout
    assert "Failures" not in result.stdout


def test_unknown_exercise_is_internal_error(config: JudgeConfig) -> None:
    result = run_submission("ch99-99-does-not-exist", "", config=config)
    assert result.status is JudgeStatus.INTERNAL_ERROR


def test_path_traversal_id_is_rejected(config: JudgeConfig) -> None:
    result = run_submission("../docs", "", config=config)
    assert result.status is JudgeStatus.INTERNAL_ERROR


def test_missing_junit_jar_is_internal_error(config: JudgeConfig, tmp_path: Path) -> None:
    broken = dataclasses.replace(config, junit_jar=tmp_path / "missing.jar")
    result = run_submission(EXERCISE, reference_solution(), config=broken)
    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert "JUnit" in result.message


def test_oversized_code_is_rejected(config: JudgeConfig) -> None:
    code = "//" + "x" * config.max_code_bytes
    result = run_submission(EXERCISE, code, config=config)
    assert result.status is JudgeStatus.COMPILE_ERROR
    assert "KB" in result.message


# --- Regression tests for the stage 1 code review ---


def test_tests_cannot_leak_through_compile_errors(config: JudgeConfig) -> None:
    code = (
        "public class Solution {\n"
        "    static Object peek = new SolutionTest();\n"
        f"    {SIGNATURE} {{ return 0; }}\n"
        "}\n"
    )
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.COMPILE_ERROR
    assert "SolutionTest.java" not in result.compile_output
    assert "DisplayName" not in result.compile_output


def test_system_exit_is_failed_without_tests(config: JudgeConfig) -> None:
    code = submission("        System.exit(0);\n        return 0;")
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.FAILED
    assert result.tests_total == 0
    assert "没有正常结束" in result.message


def test_jvm_startup_failure_is_internal_error(config: JudgeConfig) -> None:
    broken = dataclasses.replace(config, jvm_heap="not-a-size")
    result = run_submission(EXERCISE, reference_solution(), config=broken)

    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert "System.exit" not in result.message
    assert_cleaned_up(broken.work_root)


def test_user_printing_jvm_error_is_not_internal_error(config: JudgeConfig) -> None:
    code = submission(
        '        System.err.println("Error: Could not create the Java Virtual Machine.");\n'
        '        System.out.println("Error occurred during initialization of VM");\n'
        "        System.exit(1);\n"
        "        return 0;"
    )
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.FAILED
    assert "Error occurred during initialization of VM" in result.stdout


def test_child_process_is_killed_on_timeout(config: JudgeConfig) -> None:
    marker = "61.4242"  # unusual sleep duration to find the child in /proc
    code = submission(
        f'        try {{ new ProcessBuilder("sleep", "{marker}").start(); }}\n'
        '        catch (java.io.IOException e) { System.out.println("no-child"); }\n'
        "        while (true) { }"
    )
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.TIMEOUT
    assert "no-child" not in result.stdout  # the child really was started
    assert processes_mentioning(marker) == []
    assert_cleaned_up(config.work_root)


def test_missing_javac_still_cleans_up(config: JudgeConfig) -> None:
    broken = dataclasses.replace(config, javac="/nonexistent/javac")
    result = run_submission(EXERCISE, reference_solution(), config=broken)

    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert_cleaned_up(broken.work_root)


def test_exercise_without_tests_is_internal_error(
    config: JudgeConfig, tmp_path_factory: pytest.TempPathFactory, monkeypatch: pytest.MonkeyPatch
) -> None:
    root = tmp_path_factory.mktemp("exercises")
    shutil.copytree(catalog.exercises_root(), root, dirs_exist_ok=True)
    # The methods named in meta.yaml exist (so the catalog accepts it), but none is a @Test.
    methods = " ".join(f"void {m}() {{ }}" for m in ("example", "empty", "onlyYiJiao", "mixed", "maximum"))
    (root / EXERCISE / catalog.TEST_FILE).write_text(
        f"class SolutionTest {{ {methods} }}\n", encoding="utf-8"
    )
    monkeypatch.setenv("JAVA_GYM_EXERCISES_DIR", str(root))

    result = run_submission(EXERCISE, reference_solution(), config=config)

    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert "没有找到任何测试" in result.message


def test_invalid_unicode_is_rejected(config: JudgeConfig) -> None:
    code = submission('        String s = "\ud800";\n        return 0;')
    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.COMPILE_ERROR
    assert "无法识别的字符" in result.message


def test_oversized_report_is_failed_not_crash(config: JudgeConfig) -> None:
    small = dataclasses.replace(config, max_report_bytes=5_000)
    code = submission('        throw new IllegalStateException("x".repeat(20_000));')
    result = run_submission(EXERCISE, code, config=small)

    assert result.status is JudgeStatus.FAILED
    assert "报告" in result.message
    assert_cleaned_up(small.work_root)


def test_truncated_report_raises_report_error(tmp_path: Path) -> None:
    (tmp_path / "TEST-junit-jupiter.xml").write_text('<testsuite><testcase name="a', encoding="utf-8")
    with pytest.raises(ReportError):
        parse_report(tmp_path, max_chars=100, max_bytes=10_000)


def test_unexpected_error_returns_internal_error(
    config: JudgeConfig, monkeypatch: pytest.MonkeyPatch
) -> None:
    def explode(*args: object, **kwargs: object) -> None:
        raise RuntimeError("boom")

    monkeypatch.setattr(judge.runner, "_judge", explode)
    result = run_submission(EXERCISE, reference_solution(), config=config)

    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert "boom" not in result.message  # details go to the log, not the UI
    assert_cleaned_up(config.work_root)


def test_malformed_exercise_message_hides_server_paths(
    config: JudgeConfig, tmp_path_factory: pytest.TempPathFactory, monkeypatch: pytest.MonkeyPatch
) -> None:
    code = reference_solution()
    root = tmp_path_factory.mktemp("exercises")
    shutil.copytree(catalog.exercises_root(), root, dirs_exist_ok=True)
    (root / EXERCISE / "hints.md").unlink()
    monkeypatch.setenv("JAVA_GYM_EXERCISES_DIR", str(root))

    result = run_submission(EXERCISE, code, config=config)

    assert result.status is JudgeStatus.INTERNAL_ERROR
    assert "/" not in result.message
