"""Tests for app.feedback: turning judge results into UI feedback."""

from __future__ import annotations

import json

from app.feedback import (
    LineProblem,
    code_fingerprint,
    compile_problems,
    first_per_line,
    problems_payload,
    requirement_outcomes,
    runtime_problems,
    unmatched_tests,
)
from catalog import Requirement
from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult

JAVAC_OUTPUT = """Solution.java:5: error: ';' expected
        int x = 1
                 ^
Solution.java:9: warning: [removal] something
1 error
"""


def test_compile_problems() -> None:
    problems = compile_problems(JAVAC_OUTPUT)
    assert [(p.line, p.is_error) for p in problems] == [(5, True), (9, False)]
    assert problems[0].text == "';' expected"


def test_first_error_per_line_only() -> None:
    problems = [
        LineProblem(3, "first", True),
        LineProblem(3, "second", True),
        LineProblem(4, "a warning", False),
        LineProblem(5, "other line", True),
    ]
    assert [p.text for p in first_per_line(problems)] == ["first", "other line"]


def test_fingerprint_is_fnv1a_over_utf16() -> None:
    assert code_fingerprint("") == "811c9dc5:0"
    assert code_fingerprint("a") == "e40c292c:1"  # standard FNV-1a test vector
    assert code_fingerprint("存钱罐") != code_fingerprint("存钱灌")


def test_problems_payload() -> None:
    payload = json.loads(problems_payload([("int x", [LineProblem(1, "坏", True)])]))
    assert payload == [{"fingerprint": code_fingerprint("int x"), "problems": [{"line": 1, "text": "坏"}]}]


def test_signature_errors_in_test_file_are_ignored() -> None:
    assert compile_problems("SolutionTest.java:12: error: cannot find symbol") == []


def test_runtime_line_from_stack_trace() -> None:
    stderr = (
        'Exception in thread "main" java.lang.ArithmeticException: / by zero\n'
        "\tat Solution.divide(Solution.java:7)\n\tat Solution.main(Solution.java:12)\n"
    )
    result = RunResult(RunStatus.RUNTIME_ERROR, "x", stderr=stderr)
    [problem] = runtime_problems(result)
    assert problem.line == 7
    assert "ArithmeticException" in problem.text


def test_runtime_line_from_test_message() -> None:
    tests = (
        TestCaseResult("a", False, "ArithmeticException: / by zero（Solution.java 第 7 行）", "a"),
        TestCaseResult("b", False, "ArithmeticException: / by zero（Solution.java 第 7 行）", "b"),
        TestCaseResult("c", True, None, "c"),
    )
    result = JudgeResult(JudgeStatus.FAILED, "x", 1, 3, tests)
    assert [p.line for p in runtime_problems(result)] == [7]


def test_requirement_outcomes_group_tests_in_requirement_order() -> None:
    requirements = (
        Requirement("一", ("b", "a")),
        Requirement("二", ("c",)),
        Requirement("三", ("missing",)),
    )
    tests = (
        TestCaseResult("A", True, method="a"),
        TestCaseResult("B", False, "x", method="b"),
        TestCaseResult("C", True, method="c"),
        TestCaseResult("Z", True, method="z"),
    )
    outcomes = requirement_outcomes(requirements, tests)
    assert [o.passed for o in outcomes] == [False, True, None]
    assert [t.name for t in outcomes[0].tests] == ["B", "A"]
    assert [t.name for t in unmatched_tests(requirements, tests)] == ["Z"]
