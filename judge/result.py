"""Result types returned by run_submission()."""

from __future__ import annotations

from dataclasses import dataclass
from enum import Enum


class JudgeStatus(str, Enum):
    PASSED = "passed"
    FAILED = "failed"
    COMPILE_ERROR = "compile_error"
    SIGNATURE_ERROR = "signature_error"
    TIMEOUT = "timeout"
    INTERNAL_ERROR = "internal_error"


@dataclass(frozen=True)
class TestCaseResult:
    __test__ = False  # not a pytest test class

    name: str
    passed: bool
    message: str | None = None
    method: str = ""  # test method name without parameters, e.g. "example"; used to group by requirement


@dataclass(frozen=True)
class JudgeResult:
    status: JudgeStatus
    message: str  # short Chinese summary for the user
    tests_passed: int = 0
    tests_total: int = 0
    tests: tuple[TestCaseResult, ...] = ()
    compile_output: str = ""
    stdout: str = ""
    stderr: str = ""
    duration_ms: int = 0


class RunStatus(str, Enum):
    SUCCESS = "success"  # main finished with exit code 0 (compile_only: it compiled)
    COMPILE_ERROR = "compile_error"
    NO_MAIN = "no_main"  # compiled, but there is no main method to run
    RUNTIME_ERROR = "runtime_error"  # uncaught exception or non-zero exit code
    TIMEOUT = "timeout"
    INTERNAL_ERROR = "internal_error"


@dataclass(frozen=True)
class RunResult:
    """Outcome of run_program(): the program's own output, no tests involved."""

    status: RunStatus
    message: str  # short Chinese summary for the user
    compile_output: str = ""
    stdout: str = ""
    stderr: str = ""
    duration_ms: int = 0
