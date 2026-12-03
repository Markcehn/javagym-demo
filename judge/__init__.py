"""Judge: compile a Java submission and run the exercise's JUnit tests.

Public API: run_submission(exercise_id, code) -> JudgeResult (judge against the tests) and
run_program(code) -> RunResult (just run main). Must not depend on Streamlit.
"""

from judge.config import JudgeConfig, load_config
from judge.program import run_program
from judge.result import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult
from judge.runner import run_submission

__all__ = [
    "JudgeConfig",
    "JudgeResult",
    "JudgeStatus",
    "RunResult",
    "RunStatus",
    "TestCaseResult",
    "load_config",
    "run_program",
    "run_submission",
]
