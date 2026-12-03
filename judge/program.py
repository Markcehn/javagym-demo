"""run_program(): compile a submission and run its main method, without any tests.

With compile_only=True it stops after javac; the editor uses this for its background check.
"""

from __future__ import annotations

import logging
import os
import shutil
import tempfile
import time
from pathlib import Path

from judge.config import JudgeConfig, load_config
from judge.process import ProcessOutcome, run_limited
from judge.report import truncate
from judge.result import RunResult, RunStatus
from judge.runner import (
    CLASSES_DIR,
    RUN_DIR,
    SRC_DIR,
    SUBMISSION_FILE,
    encode_source,
    java_command,
    javac_command,
    jvm_failed_to_start,
)

logger = logging.getLogger(__name__)

MAIN_CLASS = "Solution"
# Printed by the java launcher when Solution has no usable main method.
NO_MAIN_MARKER = "Error: Main method"


def run_program(
    code: str, *, compile_only: bool = False, config: JudgeConfig | None = None
) -> RunResult:
    config = config or load_config()
    started = time.monotonic()
    try:
        return _run_program(code, compile_only, config, started)
    except Exception:
        # Same contract as run_submission: never raise to the caller.
        logger.exception("run_program crashed")
        return _result(RunStatus.INTERNAL_ERROR, "运行系统出错，请稍后重试", started)


def _run_program(code: str, compile_only: bool, config: JudgeConfig, started: float) -> RunResult:
    source = encode_source(code, config)
    if isinstance(source, str):
        return _result(RunStatus.COMPILE_ERROR, source, started)
    workdir = Path(tempfile.mkdtemp(prefix="java-gym-run-", dir=config.work_root))
    try:
        return _execute(source, workdir, compile_only, config, started)
    except OSError:
        # The details may contain server paths: log them, show only a short message.
        logger.exception("run_program failed")
        return _result(RunStatus.INTERNAL_ERROR, "运行系统出错，请稍后重试", started)
    finally:
        shutil.rmtree(workdir, ignore_errors=True)


def _execute(
    source: bytes, workdir: Path, compile_only: bool, config: JudgeConfig, started: float
) -> RunResult:
    src, classes, run_dir = (workdir / name for name in (SRC_DIR, CLASSES_DIR, RUN_DIR))
    for directory in (src, classes, run_dir):
        directory.mkdir()
    (src / SUBMISSION_FILE).write_bytes(source)

    def clean(text: str, already_truncated: bool) -> str:
        text = text.replace(str(workdir) + os.sep, "")
        return truncate(text, config.max_output_chars, already_truncated)

    step = _run(
        javac_command(config, classes) + ["-sourcepath", str(src), SUBMISSION_FILE],
        src, config.compile_timeout, config,
    )  # fmt: skip
    if step.timed_out:
        return _result(RunStatus.TIMEOUT, "编译超时，请稍后重试", started)
    if step.returncode != 0:
        return _result(
            RunStatus.COMPILE_ERROR,
            "编译失败，请根据下面的错误信息修改代码",
            started,
            compile_output=clean(
                step.stderr + step.stdout, step.stderr_truncated or step.stdout_truncated
            ),
        )
    if compile_only:
        return _result(RunStatus.SUCCESS, "编译通过", started)

    run = _run(
        java_command(config) + ["-cp", str(classes), MAIN_CLASS], run_dir, config.run_timeout, config
    )
    output = {
        "stdout": clean(run.stdout, run.stdout_truncated),
        "stderr": clean(run.stderr, run.stderr_truncated),
    }
    if run.timed_out:
        return _result(
            RunStatus.TIMEOUT,
            f"运行超过 {config.run_timeout:g} 秒被终止，可能存在死循环",
            started,
            **output,
        )
    if run.returncode == 0:
        return _result(RunStatus.SUCCESS, "程序运行结束", started, **output)
    if not run.stdout and run.stderr.startswith(NO_MAIN_MARKER):
        return _result(
            RunStatus.NO_MAIN,
            "代码里没有 main 方法，无法运行。请添加 public static void main(String[] args)",
            started,
        )
    if jvm_failed_to_start(run):
        logger.error("JVM failed to start: %s", run.stderr or run.stdout)
        return _result(RunStatus.INTERNAL_ERROR, "Java 虚拟机启动失败，请稍后重试", started)
    return _result(
        RunStatus.RUNTIME_ERROR,
        f"程序异常结束（退出码 {run.returncode}），请查看错误输出",
        started,
        **output,
    )


def _run(cmd: list[str], cwd: Path, timeout: float, config: JudgeConfig) -> ProcessOutcome:
    return run_limited(cmd, cwd=cwd, timeout=timeout, max_bytes=config.max_read_bytes)


def _result(status: RunStatus, message: str, started: float, **fields: str) -> RunResult:
    elapsed_ms = int((time.monotonic() - started) * 1000)
    return RunResult(status, message, duration_ms=elapsed_ms, **fields)
