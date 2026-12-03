"""Tests for app/java_syntax.js, the instant browser check, run with node (skipped without it)."""

from __future__ import annotations

import json
import shutil
import subprocess
from pathlib import Path

import pytest

from app.feedback import code_fingerprint

SCRIPT = Path(__file__).resolve().parents[1] / "app" / "java_syntax.js"
NODE = shutil.which("node")

pytestmark = pytest.mark.skipif(NODE is None, reason="node is not installed")


def _call(function: str, text: str) -> object:
    program = (
        SCRIPT.read_text(encoding="utf-8")
        + f"\nprocess.stdout.write(JSON.stringify(javaGymSyntax.{function}({json.dumps(text)})));"
    )
    done = subprocess.run(
        [NODE, "-e", program], capture_output=True, text=True, timeout=30, check=True
    )
    return json.loads(done.stdout)


def _lines(text: str) -> list[int]:
    return [p["line"] for p in _call("check", text)]  # type: ignore[union-attr]


def test_valid_code_has_no_problems() -> None:
    code = (
        "public class Solution {\n"
        "    // a comment with ( and {\n"
        "    /* block ) ] */\n"
        '    static String s = "text with } and \\" quote";\n'
        "    static char c = '{';\n"
        '    static String t = """\n        multi ) line\n        """;\n'
        "    int f(int[] a) { return a[0]; }\n"
        "}\n"
    )
    assert _call("check", code) == []


def test_unclosed_bracket_is_reported_at_its_line() -> None:
    assert _lines("class A {\n    void f() {\n        g(1;\n    }\n}\n") == [3]


def test_extra_closing_bracket() -> None:
    assert _lines("class A {\n}\n}\n") == [3]


def test_mismatched_bracket() -> None:
    problems = _call("check", "class A {\n    int x = (1 + 2];\n}\n")
    assert problems[0]["line"] == 2  # type: ignore[index]
    assert "第 2 行的 (" in problems[0]["text"]  # type: ignore[index]


def test_unclosed_string_and_comment() -> None:
    assert _lines('class A {\n    String s = "abc;\n}\n') == [2]
    assert _lines("class A {\n}\n/* never closed\n\n") == [3]


@pytest.mark.parametrize("text", ["", "a", "public class Solution {}\n", "存钱罐 😀 \t\n"])
def test_fingerprint_matches_python(text: str) -> None:
    assert _call("fingerprint", text) == code_fingerprint(text)


def test_missing_closer_inside_block_resynchronises() -> None:
    # Only line 3 is wrong; the braces after it still pair up correctly.
    assert _lines("class A {\n    void f() {\n        g(1;\n    }\n    void h() { }\n}\n") == [3]


def test_backslash_at_line_end_keeps_line_numbers() -> None:
    # The string on line 2 is unfinished; the "(" on line 4 must still be reported on line 4.
    assert _lines('class A {\n  String s = "C:\\\n  int x = 1;\n  int y = (2;\n}\n') == [2, 4]
