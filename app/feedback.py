"""Turn judge results into UI feedback. Pure functions, no Streamlit, so they are easy to test."""

import json
import re
from dataclasses import dataclass

from catalog import Requirement
from judge import JudgeResult, RunResult, TestCaseResult

# javac: "Solution.java:5: error: ';' expected"
COMPILE_MESSAGE = re.compile(r"^Solution\.java:(\d+): (error|warning): (.+)$", re.MULTILINE)
# java stack trace: "at Solution.main(Solution.java:7)"; judge test message: "（Solution.java 第 7 行）"
STACK_FRAME = re.compile(r"\(Solution\.java:(\d+)\)")
JUDGE_LINE_NOTE = re.compile(r"Solution\.java 第 (\d+) 行")


@dataclass(frozen=True)
class LineProblem:
    line: int  # 1-based
    text: str
    is_error: bool  # False for compiler warnings


@dataclass(frozen=True)
class RequirementOutcome:
    requirement: Requirement
    passed: bool | None  # None: none of its tests ran (e.g. compile error)
    tests: tuple[TestCaseResult, ...]


def compile_problems(compile_output: str) -> list[LineProblem]:
    return [
        LineProblem(int(m.group(1)), m.group(3), m.group(2) == "error")
        for m in COMPILE_MESSAGE.finditer(compile_output)
    ]


def runtime_problems(result: JudgeResult | RunResult) -> list[LineProblem]:
    """Lines in Solution.java where an exception was thrown, first occurrence only."""
    if isinstance(result, RunResult):
        frame = STACK_FRAME.search(result.stderr)
        lines = [int(frame.group(1))] if frame else []
        exception = result.stderr.splitlines()[0] if result.stderr else ""
        return [LineProblem(line, exception, True) for line in lines]
    problems: dict[int, LineProblem] = {}
    for test in result.tests:
        match = JUDGE_LINE_NOTE.search(test.message or "")
        if match and int(match.group(1)) not in problems:
            line = int(match.group(1))
            problems[line] = LineProblem(line, f"{test.name}：{test.message}", True)
    return list(problems.values())


def first_per_line(problems: list[LineProblem]) -> list[LineProblem]:
    """Keep the first error of each line; warnings are not marked in the editor."""
    seen: set[int] = set()
    kept = []
    for problem in problems:
        if problem.is_error and problem.line not in seen:
            seen.add(problem.line)
            kept.append(problem)
    return kept


def code_fingerprint(code: str) -> str:
    """FNV-1a over UTF-16 code units plus length; must match fingerprint() in java_syntax.js."""
    data = code.encode("utf-16-le")
    value = 0x811C9DC5
    for i in range(0, len(data), 2):
        value ^= data[i] | data[i + 1] << 8
        value = (value * 0x01000193) & 0xFFFFFFFF
    return f"{value:x}:{len(data) // 2}"


def problems_payload(entries: list[tuple[str, list[LineProblem]]]) -> str:
    """JSON for the page helper: per code version, the problems to mark in the editor.

    The browser only shows an entry whose fingerprint matches the editor's current text,
    so marks for code that has been edited since are never drawn on the wrong lines.
    """
    return json.dumps(
        [
            {
                "fingerprint": code_fingerprint(code),
                "problems": [{"line": p.line, "text": p.text} for p in first_per_line(problems)],
            }
            for code, problems in entries
        ],
        ensure_ascii=False,
    )


def requirement_outcomes(
    requirements: tuple[Requirement, ...], tests: tuple[TestCaseResult, ...]
) -> list[RequirementOutcome]:
    """Group test results by requirement, in the order the requirements are listed."""
    outcomes = []
    for requirement in requirements:
        results = tuple(
            test for method in requirement.tests for test in tests if test.method == method
        )
        passed = all(t.passed for t in results) if results else None
        outcomes.append(RequirementOutcome(requirement, passed, results))
    return outcomes


def unmatched_tests(
    requirements: tuple[Requirement, ...], tests: tuple[TestCaseResult, ...]
) -> tuple[TestCaseResult, ...]:
    """Tests that belong to no requirement; `judge check` normally prevents this."""
    listed = {method for r in requirements for method in r.tests}
    return tuple(t for t in tests if t.method not in listed)
