"""Pure helpers of the app: saved-result encoding and Markdown splitting."""

from app.saved_results import decode_outcome, encode_outcome
from app.style import DIAGRAM_ROLES, key_point_html, markdown_pieces, styled_dot, without_title
from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult


def test_judge_result_round_trips() -> None:
    result = JudgeResult(
        JudgeStatus.FAILED,
        "通过 1 / 2 个测试",
        1,
        2,
        (TestCaseResult("示例", True, None, "example"), TestCaseResult("空", False, "期望 0")),
        stdout="hi\n",
        duration_ms=812,
    )
    assert decode_outcome(encode_outcome(result, "class Solution {}")) == (
        result,
        "class Solution {}",
    )


def test_run_result_round_trips() -> None:
    result = RunResult(RunStatus.SUCCESS, "程序正常结束", stdout="1\n2\n")
    assert decode_outcome(encode_outcome(result, "code")) == (result, "code")


def test_unreadable_saved_result_is_ignored() -> None:
    assert decode_outcome(None) is None
    assert decode_outcome("not json") is None
    assert decode_outcome('{"kind": "run", "code": "x", "result": {"status": "nope"}}') is None
    assert decode_outcome('{"kind": "other", "code": "x", "result": {}}') is None


def test_markdown_pieces_split_out_fenced_blocks() -> None:
    text = "intro\n\n```java\nint x = 1;\n```\n\nmiddle\n\n```dot\ndigraph { a -> b }\n```\n\n```\nplain\n```"
    assert markdown_pieces(text) == [
        ("markdown", "intro"),
        ("java", "int x = 1;"),
        ("markdown", "middle"),
        ("dot", "digraph { a -> b }"),
        ("text", "plain"),
    ]
    assert markdown_pieces("- item\n\n  ```java\n  x\n  ```") == [
        ("markdown", "- item\n\n  ```java\n  x\n  ```")  # indented fences stay Markdown
    ]


def test_without_title_drops_only_a_leading_h1() -> None:
    assert without_title("# 存钱罐\n\n小林有一个存钱罐。\n") == "小林有一个存钱罐。\n"
    assert without_title("## 任务\n\n写代码") == "## 任务\n\n写代码"  # not an h1: kept


def test_styled_dot_adds_defaults_roles_and_two_line_labels() -> None:
    source = (
        'digraph {\n    a [label="Name\\nwhat it is", class="error"];\n'
        '    a -> b [label="x\\ny", class="error-path"];\n}'
    )
    styled = styled_dot(source)
    assert styled.index("node [") < styled.index("a [")  # defaults first, so nodes override them
    assert DIAGRAM_ROLES["error"] in styled and DIAGRAM_ROLES["error-path"] in styled
    assert "label=<<b>Name</b><br/>" in styled
    assert 'label="x\\ny"' in styled  # edge labels stay plain text


def test_key_point_html_escapes_and_formats() -> None:
    html = key_point_html("会写", "用 `a < b` 和 **加粗**")
    assert "⭐ 重点 · 会写" in html
    assert "<code>a &lt; b</code>" in html and "<b>加粗</b>" in html
    assert html == key_point_html("会写", "用 `a < b` 和 **加粗**")  # same cheer every rerun
