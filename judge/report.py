"""Parse JUnit console launcher output: the legacy XML report and the console text."""

from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from pathlib import Path

from judge.result import TestCaseResult

JUPITER_REPORT = "TEST-junit-jupiter.xml"
DISPLAY_NAME_PREFIX = "display-name: "
TEST_CLASS = "SolutionTest"
ASSERTION_ERROR = "org.opentest4j.AssertionFailedError"
# First stack frame inside the user's class, e.g. "at Solution.add(Solution.java:7)"
USER_FRAME = re.compile(r"at Solution\.[\w$<>]+\(Solution\.java:(\d+)\)")
# With --details=none the launcher prints its summary only after all tests have run:
# an optional "Failures (n):" block followed by "Test run finished after ...".
FAILURES_HEADER = re.compile(r"\n*Failures \(\d+\):\n")
RUN_FINISHED = "Test run finished after "


class ReportError(Exception):
    """The report exists but cannot be used (too large or not valid XML)."""


def parse_report(
    reports_dir: Path, max_chars: int, max_bytes: int
) -> list[TestCaseResult] | None:
    """Return one result per test, or None if the report was not written."""
    path = reports_dir / JUPITER_REPORT
    if not path.is_file():
        return None
    size = path.stat().st_size
    if size > max_bytes:
        raise ReportError(f"report is {size} bytes, limit is {max_bytes}")
    try:
        root = ET.parse(path).getroot()
    except ET.ParseError as exc:
        # e.g. the JVM ran out of memory while writing a huge failure message
        raise ReportError(f"report is not valid XML: {exc}") from exc
    return [_parse_case(case, max_chars) for case in root.iter("testcase")]


def user_stdout(console: str) -> str:
    """Strip the launcher's summary from captured stdout, keeping the user's own output."""
    # Search from the end, so user output that looks like a summary is kept.
    end = console.rfind(RUN_FINISHED)
    if end == -1:
        return console  # no summary, e.g. output was truncated
    failures = list(FAILURES_HEADER.finditer(console, 0, end))
    if failures:
        end = failures[-1].start()
    return console[:end].rstrip("\n")


def truncate(text: str, limit: int, already_truncated: bool = False) -> str:
    if len(text) <= limit and not already_truncated:
        return text
    return text[:limit] + "\n…（输出过长，已截断）"


def _parse_case(case: ET.Element, max_chars: int) -> TestCaseResult:
    # The testcase name is "example()" or, for parameterized tests, "isLeap(int)[2]".
    raw_name = case.get("name", "?")
    method = raw_name.split("(", 1)[0]
    name = _display_name(case.findtext("system-out") or "") or raw_name
    problem = case.find("failure")
    if problem is None:
        problem = case.find("error")
    if problem is not None:
        return TestCaseResult(name, False, truncate(_describe(problem), max_chars), method)
    if case.find("skipped") is not None:
        return TestCaseResult(name, False, "测试被跳过", method)
    return TestCaseResult(name, True, method=method)


def _display_name(system_out: str) -> str | None:
    # e.g. "display-name: JUnit Jupiter > SolutionTest > 空存钱罐"
    for line in system_out.splitlines():
        if line.startswith(DISPLAY_NAME_PREFIX):
            parts = line[len(DISPLAY_NAME_PREFIX):].split(" > ")
            if TEST_CLASS in parts:
                parts = parts[parts.index(TEST_CLASS) + 1:]
            return " > ".join(parts) or None
    return None


def _describe(problem: ET.Element) -> str:
    error_type = problem.get("type", "")
    message = problem.get("message")
    if error_type == ASSERTION_ERROR:
        return message or "断言失败"

    # An exception thrown by the user's code: name it and point to the line.
    short_type = error_type.rsplit(".", 1)[-1] or "Exception"
    text = f"{short_type}: {message}" if message else short_type
    frame = USER_FRAME.search(problem.text or "")
    if frame:
        text += f"（Solution.java 第 {frame.group(1)} 行）"
    return text
