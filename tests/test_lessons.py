"""Lessons: format checks, and every Java program in them compiles with --release 17 and prints
what the lesson claims (shown output blocks and the correct option of output quizzes)."""

import re
import shutil
import subprocess
from pathlib import Path

import pytest

import catalog
from app.style import DIAGRAM_ROLES, KEY_POINT, styled_dot
from catalog import CatalogError, Example, Quiz
from catalog.lessons import parse_lesson

JAVA_BLOCK = re.compile(r"```java\n(?P<code>.*?)```", re.DOTALL)
CLASS_NAME = re.compile(r"public\s+class\s+(\w+)")
LINE_COMMENT = re.compile(r"//(.*)$", re.MULTILINE)
CJK = re.compile(r"[\u4e00-\u9fff]")
DOT_BLOCK = re.compile(r"^```dot\n(?P<dot>.*?)^```", re.MULTILINE | re.DOTALL)
DOT_CLASS = re.compile(r'\bclass="([\w-]+)"')
TAG = re.compile(r":(\w+)-background\[")
MINI_BLOCK = re.compile(r"^```mini\n(?P<code>.*?)^```", re.MULTILINE | re.DOTALL)
MINI_RESULT = "// 结果："
MINI_ITEM = re.compile(r"^(?P<name>[A-Za-z_][\w.\[\]()]*) = (?P<value>.+)$")
MINI_MAX_CODE_LINES = 6
TAG_COLOURS = {"green", "violet", "red"}  # concept / Java keyword or syntax / mistake (README 9)


def _programs() -> list[tuple[str, str, str | None]]:
    """(test id, code, expected output or None) for every full program in every lesson."""
    programs: list[tuple[str, str, str | None]] = []
    for lesson in catalog.list_lessons():
        number = 0
        for part in lesson.parts:
            if isinstance(part, Quiz):
                if "static void main" in part.code:
                    number += 1
                    expected = part.options[part.answer] + "\n" if part.kind == "output" else None
                    programs.append((f"{lesson.chapter}-{number}", part.code, expected))
            elif isinstance(part, Example):
                number += 1
                programs.append((f"{lesson.chapter}-{number}", part.code, part.output))
            else:
                for match in JAVA_BLOCK.finditer(part):
                    if "static void main" in match["code"]:
                        number += 1
                        programs.append((f"{lesson.chapter}-{number}", match["code"], None))
    return programs


def _lesson_code(lesson: catalog.Lesson) -> list[str]:
    code: list[str] = []
    for part in lesson.parts:
        if isinstance(part, (Quiz, Example)):
            code.append(part.code)
        else:
            code.extend(m["code"] for m in JAVA_BLOCK.finditer(part))
            code.extend(m["code"] for m in MINI_BLOCK.finditer(part))
    return code


def _minis(lesson: catalog.Lesson) -> list[str]:
    return [m["code"] for p in lesson.parts if isinstance(p, str) for m in MINI_BLOCK.finditer(p)]


def _mini_checks(code: str) -> list[tuple[str, str]]:
    """(expression, expected text) for each item of the final "// 结果：a = 5，x = 6" line."""
    last = code.rstrip("\n").splitlines()[-1]
    checks = []
    for item in last.removeprefix(MINI_RESULT).split("，"):
        match = MINI_ITEM.match(item.strip())
        assert match, f"result item must be 'name = value': {item!r} in\n{code}"
        value = match["value"]
        if len(value) >= 2 and value[0] == value[-1] and value[0] in "\"'":
            value = value[1:-1]  # "a12" / 'A' are shown with quotes, printed without
        checks.append((match["name"], value))
    return checks


PROGRAMS = _programs()


def test_there_are_lessons_with_programs() -> None:
    assert catalog.get_lesson("ch01") is not None
    assert PROGRAMS


@pytest.mark.parametrize(("code", "expected"), [p[1:] for p in PROGRAMS], ids=[p[0] for p in PROGRAMS])
def test_program_compiles_on_java17_and_prints_what_lesson_says(
    tmp_path: Path, code: str, expected: str | None
) -> None:
    match = CLASS_NAME.search(code)
    assert match, "a full program needs a public class"
    name = match[1]
    (tmp_path / f"{name}.java").write_text(code, encoding="utf-8")
    compiled = subprocess.run(
        ["javac", "--release", "17", "-encoding", "UTF-8", f"{name}.java"],
        cwd=tmp_path, capture_output=True, text=True, timeout=60,
    )
    assert compiled.returncode == 0, compiled.stderr
    ran = subprocess.run(
        ["java", "-Dstdout.encoding=UTF-8", "-cp", ".", name],
        cwd=tmp_path, capture_output=True, text=True, encoding="utf-8", timeout=30,
    )
    assert ran.returncode == 0, ran.stderr
    if expected is not None:
        assert ran.stdout == expected


def test_example_needs_main() -> None:
    for lesson in catalog.list_lessons():
        for part in lesson.parts:
            if isinstance(part, Example):
                assert "static void main" in part.code, f"{lesson.chapter}: example without main"
                assert "```" not in part.code, f"{lesson.chapter}: example swallowed a fence"


def test_example_codes_are_unique_per_chapter() -> None:
    """The saved "已运行" state is keyed by the example's code (app/lesson.py example_key)."""
    for lesson in catalog.list_lessons():
        codes = [p.code for p in lesson.parts if isinstance(p, Example)]
        assert len(codes) == len(set(codes)), f"{lesson.chapter}: two examples with the same code"


def test_output_quiz_needs_main() -> None:
    """Only full programs are compiled and run, so an output quiz must be one to be checked."""
    for lesson in catalog.list_lessons():
        for part in lesson.parts:
            if isinstance(part, Quiz) and part.kind == "output":
                assert "static void main" in part.code, (
                    f"{lesson.chapter}: output quiz without main cannot be checked"
                )


def test_code_comments_are_chinese() -> None:
    """Comments with words must be Chinese; comments with only numbers/symbols are fine."""
    for lesson in catalog.list_lessons():
        for code in _lesson_code(lesson):
            for comment in LINE_COMMENT.findall(code):
                if re.search(r"[A-Za-z]{2,}", comment):
                    assert CJK.search(comment), f"{lesson.chapter}: English comment //{comment}"


def _texts(lesson: catalog.Lesson) -> list[str]:
    texts = [p for p in lesson.parts if isinstance(p, str)]
    return texts + [p.explanation for p in lesson.parts if isinstance(p, Quiz)]


def test_term_tags_use_the_agreed_colours() -> None:
    for lesson in catalog.list_lessons():
        for text in _texts(lesson):
            for colour in TAG.findall(text):
                assert colour in TAG_COLOURS, f"{lesson.chapter}: tag colour {colour!r}"
            assert not re.search(r"``:\w+-background\[", text), f"{lesson.chapter}: a tag in a code span shows as raw text"


@pytest.mark.skipif(shutil.which("dot") is None, reason="Graphviz dot is not installed")
def test_diagrams_are_valid_graphviz() -> None:
    for lesson in catalog.list_lessons():
        for text in _texts(lesson):
            for match in DOT_BLOCK.finditer(text):
                classes = set(DOT_CLASS.findall(match["dot"]))
                assert classes <= set(DIAGRAM_ROLES), f"{lesson.chapter}: unknown class {classes}"
                done = subprocess.run(
                    ["dot", "-Tsvg"], input=styled_dot(match["dot"]), capture_output=True, text=True, timeout=20
                )
                assert done.returncode == 0 and not done.stderr, f"{lesson.chapter}: {done.stderr}"


def test_every_quiz_is_valid_and_lesson_has_one_or_two() -> None:
    """The 1~2 rule is for the lesson itself; the course supplement may add any number."""
    assert catalog.list_lessons()  # parses every quiz, including the supplements
    for path in sorted((catalog.exercises_root() / "lessons").glob("ch*.md")):
        lesson = parse_lesson(path.stem, path.read_text(encoding="utf-8"))
        quizzes = [p for p in lesson.parts if isinstance(p, Quiz)]
        assert 1 <= len(quizzes) <= 2, lesson.chapter


def test_course_supplement_follows_the_lesson(tmp_path: Path) -> None:
    (tmp_path / "lessons").mkdir()
    (tmp_path / "course" / "lessons").mkdir(parents=True)
    (tmp_path / "chapters.yaml").write_text(
        "- {id: ch01, title: T, order: 1, description: D, course: both, midterm: true, lecture: 1}\n"
    )
    (tmp_path / "lessons" / "ch01.md").write_text("lesson text\n", encoding="utf-8")
    (tmp_path / "course" / "lessons" / "ch01.md").write_text("## 综合练习\n", encoding="utf-8")
    lesson = catalog.get_lesson("ch01", tmp_path)
    assert lesson is not None
    assert "lesson text" in lesson.parts[0] and lesson.parts[0].endswith("## 综合练习")


def test_parse_splits_text_and_quizzes() -> None:
    text = (
        "intro\n\n```quiz\nkind: choice\nquestion: q?\noptions: [7, true]\n"
        "answer: 2\nexplanation: e\n```\n\noutro\n"
    )
    lesson = parse_lesson("ch09", text)
    assert lesson.parts[0] == "intro" and lesson.parts[2] == "outro"
    quiz = lesson.parts[1]
    assert isinstance(quiz, Quiz)
    assert quiz.options == ("7", "true") and quiz.answer == 1 and quiz.code == ""


def test_parse_finds_examples() -> None:
    text = (
        "intro\n\n```java\npublic class A {}\n```\n\n运行结果：\n\n```text\nhi\n```\n\n"
        "```java\nint x = 1;\n```\n\ntext\n\n```java\npublic class B {}\n```\n\n运行结果：\n\n```text\nyo\n```\n"
    )
    lesson = parse_lesson("ch09", text)
    assert lesson.parts[1] == Example(code="public class A {}", output="hi\n")
    assert isinstance(lesson.parts[2], str) and "int x = 1;" in lesson.parts[2]
    assert lesson.parts[3] == Example(code="public class B {}", output="yo\n")  # snippet not swallowed


@pytest.mark.parametrize(
    ("body", "message"),
    [
        ("kind: guess\nquestion: q\noptions: [a, b]\nanswer: 1\nexplanation: e", "kind"),
        ("kind: output\nquestion: q\noptions: [a, b]\nanswer: 1\nexplanation: e", "needs code"),
        ("kind: choice\nquestion: q\noptions: [a]\nanswer: 1\nexplanation: e", "options"),
        ("kind: choice\nquestion: q\noptions: [a, a]\nanswer: 1\nexplanation: e", "duplicate"),
        ("kind: choice\nquestion: q\noptions: [a, b]\nanswer: 0\nexplanation: e", "answer"),
        ("kind: choice\nquestion: q\noptions: [a, b]\nanswer: 1", "missing"),
        ("kind: [unclosed", "YAML"),
    ],
)
def test_malformed_quiz_is_rejected(body: str, message: str) -> None:
    with pytest.raises(CatalogError, match=message):
        parse_lesson("ch09", f"text\n\n```quiz\n{body}\n```\n")


def test_missing_lesson_is_none_and_bad_id_rejected() -> None:
    assert catalog.get_lesson("ch99") is None
    with pytest.raises(CatalogError):
        catalog.get_lesson("../ch01")


def test_lessons_folder_is_not_an_exercise() -> None:
    assert all(e.id != "lessons" for e in catalog.list_exercises())


def test_key_points_are_well_formed() -> None:
    for lesson in catalog.list_lessons():
        lines = [l for text in _texts(lesson) for l in text.splitlines() if l.startswith("⭐")]
        assert 1 <= len(lines), f"{lesson.chapter}: no key point"
        for line in lines:
            assert KEY_POINT.fullmatch(line), f"{lesson.chapter}: malformed key point {line!r}"


def test_mini_examples_are_short_statements_ending_with_result() -> None:
    for lesson in catalog.list_lessons():
        for code in _minis(lesson):
            lines = [l for l in code.splitlines() if l.strip()]
            code_lines = [l for l in lines if not l.strip().startswith("//")]
            assert 1 <= len(code_lines) <= MINI_MAX_CODE_LINES, f"{lesson.chapter}: mini too long\n{code}"
            assert lines[-1].startswith(MINI_RESULT), f"{lesson.chapter}: mini must end with {MINI_RESULT}\n{code}"
            assert "class " not in code and "static void main" not in code, f"{lesson.chapter}: mini is statements only"
            _mini_checks(code)


@pytest.mark.parametrize("lesson", catalog.list_lessons(), ids=lambda l: l.chapter)
def test_mini_examples_compute_what_they_claim(tmp_path: Path, lesson: catalog.Lesson) -> None:
    """Each mini runs inside its own method; every value in its 结果 line is printed and compared."""
    minis = _minis(lesson)
    if not minis:
        pytest.skip("no mini examples")
    methods, expected = [], []
    for number, code in enumerate(minis, 1):
        prints = []
        for name, value in _mini_checks(code):
            prints.append(f'System.out.println("{number}: " + String.valueOf({name}));')
            expected.append(f"{number}: {value}")
        methods.append(f"static void mini{number}() {{\n{code}\n{chr(10).join(prints)}\n}}")
    calls = " ".join(f"mini{n}();" for n in range(1, len(minis) + 1))
    source = "import java.util.*;\npublic class MiniCheck {\n" + "\n".join(methods) + f"\npublic static void main(String[] a) {{ {calls} }}\n}}\n"
    (tmp_path / "MiniCheck.java").write_text(source, encoding="utf-8")
    compiled = subprocess.run(
        ["javac", "--release", "17", "-encoding", "UTF-8", "MiniCheck.java"],
        cwd=tmp_path, capture_output=True, text=True, timeout=60,
    )
    assert compiled.returncode == 0, compiled.stderr
    ran = subprocess.run(
        ["java", "-Dstdout.encoding=UTF-8", "-cp", ".", "MiniCheck"],
        cwd=tmp_path, capture_output=True, text=True, encoding="utf-8", timeout=30,
    )
    assert ran.returncode == 0, ran.stderr
    assert ran.stdout.splitlines() == expected
