"""run_submission(): compile a submission and run the exercise's JUnit tests against it."""

from __future__ import annotations

import logging
import os
import shutil
import tempfile
import time
from dataclasses import replace
from pathlib import Path

import catalog
from judge.config import JudgeConfig, load_config
from judge.process import ProcessOutcome, run_limited
from judge.report import ReportError, parse_report, truncate, user_stdout
from judge.result import JudgeResult, JudgeStatus

logger = logging.getLogger(__name__)

JAVA_RELEASE = "17"
SUBMISSION_FILE = "Solution.java"
# Layout of the temp directory. The tests live apart from the submission and are only
# copied in after the submission compiled, so javac can never pull them into step 1.
SRC_DIR = "src"
TESTS_DIR = "tests"
CLASSES_DIR = "out"
RUN_DIR = "run"  # working directory of the test JVM
REPORTS_DIR = "reports"
# Printed by the JVM itself when it cannot start (bad flag, not enough memory, ...).
JVM_STARTUP_ERRORS = (
    "Error occurred during initialization of VM",
    "Could not create the Java Virtual Machine",
    "Unable to access jarfile",
)


def run_submission(
    exercise_id: str, code: str, *, config: JudgeConfig | None = None
) -> JudgeResult:
    config = config or load_config()
    started = time.monotonic()
    try:
        return _run_submission(exercise_id, code, config, started)
    except Exception:
        # Last line of defence: callers such as the UI always get a JudgeResult.
        logger.exception("judge crashed for exercise %s", exercise_id)
        return _internal_error("判题系统出错，请稍后重试", started)


def _run_submission(
    exercise_id: str, code: str, config: JudgeConfig, started: float
) -> JudgeResult:
    try:
        exercise = catalog.get_exercise(exercise_id)
    except catalog.CatalogError:
        # The details may contain server paths: log them, show only a short message.
        logger.exception("exercise %s is unavailable", exercise_id)
        return _internal_error("这道题暂时无法使用，请稍后重试", started)
    jar = config.junit_jar
    if jar is None or not jar.is_file():
        return _internal_error("找不到 JUnit jar，请按 vendor/README.md 下载", started)
    source = encode_source(code, config)
    if isinstance(source, str):
        return _result(JudgeStatus.COMPILE_ERROR, source, started)

    workdir = Path(tempfile.mkdtemp(prefix="java-gym-", dir=config.work_root))
    try:
        return _judge(exercise.path / catalog.TEST_FILE, source, jar, workdir, config, started)
    except OSError:
        # e.g. javac/java not installed, or disk full; the details may contain server paths
        logger.exception("judge failed for exercise %s", exercise_id)
        return _internal_error("判题系统出错，请稍后重试", started)
    finally:
        shutil.rmtree(workdir, ignore_errors=True)


def _judge(
    test_file: Path, source: bytes, jar: Path, workdir: Path, config: JudgeConfig, started: float
) -> JudgeResult:
    src, tests_dir, classes, run_dir, reports = (
        workdir / name for name in (SRC_DIR, TESTS_DIR, CLASSES_DIR, RUN_DIR, REPORTS_DIR)
    )
    for directory in (src, tests_dir, classes, run_dir):
        directory.mkdir()
    (src / SUBMISSION_FILE).write_bytes(source)

    def clean(text: str, already_truncated: bool = False) -> str:
        # Hide the temp directory from anything shown to the user.
        text = text.replace(str(workdir) + os.sep, "")
        return truncate(text, config.max_output_chars, already_truncated)

    def compile_output(outcome: ProcessOutcome) -> str:
        return clean(
            outcome.stderr + outcome.stdout, outcome.stderr_truncated or outcome.stdout_truncated
        )

    javac = javac_command(config, classes)

    # Step 1: the submission alone, run inside src/ so errors read "Solution.java:3: ...".
    # -sourcepath limits javac to src/, which contains nothing but the submission.
    step = _run(javac + ["-sourcepath", str(src), SUBMISSION_FILE], src, config.compile_timeout, config)
    if step.timed_out:
        return _result(JudgeStatus.TIMEOUT, "编译超时，请稍后重试", started)
    if step.returncode != 0:
        return _result(
            JudgeStatus.COMPILE_ERROR,
            "编译失败，请根据下面的错误信息修改代码",
            started,
            compile_output=compile_output(step),
        )

    # Step 2: the tests; failing here means the required method signature is not met.
    shutil.copyfile(test_file, tests_dir / catalog.TEST_FILE)
    classpath = os.pathsep.join([str(classes), str(jar)])
    step = _run(
        javac + ["-cp", classpath, catalog.TEST_FILE], tests_dir, config.compile_timeout, config
    )
    if step.timed_out:
        return _result(JudgeStatus.TIMEOUT, "编译超时，请稍后重试", started)
    if step.returncode != 0:
        return _result(
            JudgeStatus.SIGNATURE_ERROR,
            "代码能编译，但方法名、参数或返回类型与题目要求不一致",
            started,
            compile_output=compile_output(step),
        )

    # Step 3: run the tests. Absolute paths keep the command line traceable to this workdir.
    java = java_command(config) + [
        "-jar", str(jar),
        "execute",
        "--class-path", str(classes),
        "--select-class", "SolutionTest",
        "--disable-banner",
        "--disable-ansi-colors",
        "--details=none",
        f"--reports-dir={reports}",
    ]  # fmt: skip
    run = _run(java, run_dir, config.run_timeout, config)
    stdout = run.stdout if run.timed_out else user_stdout(run.stdout)
    output = {
        "stdout": clean(stdout, run.stdout_truncated),
        "stderr": clean(run.stderr, run.stderr_truncated),
    }
    if run.timed_out:
        return _result(
            JudgeStatus.TIMEOUT,
            f"运行超过 {config.run_timeout:g} 秒被终止，可能存在死循环",
            started,
            **output,
        )

    try:
        tests = parse_report(reports, config.max_output_chars, config.max_report_bytes)
    except ReportError as exc:
        logger.warning("unusable JUnit report: %s", exc)
        return _result(
            JudgeStatus.FAILED, "测试报告无法读取（程序输出或异常信息过大）", started, **output
        )
    if tests is None:
        if jvm_failed_to_start(run):
            logger.error("JVM failed to start: %s", run.stderr or run.stdout)
            return _internal_error("Java 虚拟机启动失败，请稍后重试", started)
        return _result(
            JudgeStatus.FAILED,
            "测试没有正常结束（可能调用了 System.exit，或程序异常退出），请查看下方输出",
            started,
            **output,
        )
    if not tests:
        return _result(JudgeStatus.INTERNAL_ERROR, "这道题没有找到任何测试", started, **output)

    # Exception messages may mention the temp directory, e.g. a FileNotFoundException.
    tests = [replace(t, message=clean(t.message)) if t.message else t for t in tests]
    passed = sum(t.passed for t in tests)
    total = len(tests)
    if passed == total:
        status, message = JudgeStatus.PASSED, f"全部 {total} 个测试通过！"
    else:
        status, message = JudgeStatus.FAILED, f"通过 {passed} / {total} 个测试"
    return _result(
        status, message, started, tests_passed=passed, tests_total=total, tests=tuple(tests),
        **output,
    )  # fmt: skip


def encode_source(code: str, config: JudgeConfig) -> bytes | str:
    """Return the UTF-8 source, or a Chinese message explaining why it is rejected."""
    try:
        source = code.encode("utf-8")
    except UnicodeEncodeError:
        # e.g. a lone surrogate such as "\ud800" pasted into the editor
        return "代码中含有无法识别的字符，请删除后重试"
    if len(source) > config.max_code_bytes:
        return f"代码超过 {config.max_code_bytes // 1024} KB 上限"
    return source


def javac_command(config: JudgeConfig, classes: Path) -> list[str]:
    """javac with the fixed release and encoding, writing classes to `classes`."""
    return [config.javac, "--release", JAVA_RELEASE, "-encoding", "UTF-8", "-d", str(classes)]


def java_command(config: JudgeConfig) -> list[str]:
    """java with the memory limits of spec 4.4; callers append what to run."""
    return [
        config.java,
        f"-Xmx{config.jvm_heap}",
        f"-Xss{config.jvm_stack}",
        f"-XX:MaxDirectMemorySize={config.jvm_direct_memory}",
        f"-XX:MaxMetaspaceSize={config.jvm_metaspace}",
        "-XX:+UseSerialGC",
        "-Dfile.encoding=UTF-8",
        "-Dstdout.encoding=UTF-8",
        "-Dstderr.encoding=UTF-8",
    ]


def jvm_failed_to_start(run: ProcessOutcome) -> bool:
    # A JVM that never started ran no user code: nothing on stdout, exit code 1,
    # and its own error on stderr. User output alone cannot satisfy all three.
    return (
        run.returncode == 1
        and not run.stdout
        and any(marker in run.stderr for marker in JVM_STARTUP_ERRORS)
    )


def _run(cmd: list[str], cwd: Path, timeout: float, config: JudgeConfig) -> ProcessOutcome:
    return run_limited(cmd, cwd=cwd, timeout=timeout, max_bytes=config.max_read_bytes)


def _result(status: JudgeStatus, message: str, started: float, **fields: object) -> JudgeResult:
    return JudgeResult(status, message, duration_ms=_elapsed_ms(started), **fields)  # type: ignore[arg-type]


def _internal_error(message: str, started: float) -> JudgeResult:
    return _result(JudgeStatus.INTERNAL_ERROR, message, started)


def _elapsed_ms(started: float) -> int:
    return int((time.monotonic() - started) * 1000)
