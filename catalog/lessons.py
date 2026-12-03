"""Read lessons: exercises/lessons/chNN.md, Markdown with examples and ```quiz blocks.

Format: exercises/README.md section 9.
"""

from __future__ import annotations

import re
from pathlib import Path
from typing import Any

import yaml

from catalog.loader import (
    CHAPTER_ID,
    COURSE_DIR,
    LESSONS_DIR,
    CatalogError,
    _check_fields,
    _non_empty_str,
    _read,
    exercises_root,
    list_chapters,
)
from catalog.models import Example, Lesson, Quiz

# A ```quiz block, or an example: a ```java block followed by "运行结果：" and a ```text block.
BLOCK = re.compile(
    r"^```quiz[ \t]*\n(?P<quiz>.*?)^```[ \t]*$"
    # (?:(?!```).)*? cannot run past a closing fence, so a plain snippet is never swallowed.
    r"|^```java[ \t]*\n(?P<code>(?:(?!```).)*?)^```[ \t]*\n\s*运行结果：[ \t]*\n+"
    r"```text[ \t]*\n(?P<output>(?:(?!```).)*?)^```[ \t]*$",
    re.MULTILINE | re.DOTALL,
)
QUIZ_KINDS = frozenset({"choice", "output"})
QUIZ_REQUIRED = frozenset({"kind", "question", "options", "answer", "explanation"})
QUIZ_OPTIONAL = frozenset({"code"})
MIN_OPTIONS = 2
MAX_OPTIONS = 4


def get_lesson(chapter_id: str, root: Path | None = None) -> Lesson | None:
    """The lesson of a chapter, or None if the chapter has none yet. Malformed → CatalogError."""
    root = root or exercises_root()
    # Validating the id first also rules out path tricks such as "../x".
    if not CHAPTER_ID.match(chapter_id):
        raise CatalogError(f"invalid chapter id {chapter_id!r}")
    # The course supplement (quizzes from the courses' own tasks, 综合练习) follows the lesson.
    paths = [root / LESSONS_DIR / f"{chapter_id}.md", root / COURSE_DIR / LESSONS_DIR / f"{chapter_id}.md"]
    texts = [_read(p, p.relative_to(root).as_posix()) for p in paths if p.is_file()]
    if not texts:
        return None
    return parse_lesson(chapter_id, "\n\n".join(t.rstrip() for t in texts) + "\n")


def list_lessons(root: Path | None = None) -> list[Lesson]:
    """All lessons in chapter order (strict, for tests)."""
    root = root or exercises_root()
    lessons = [get_lesson(c.id, root) for c in list_chapters(root)]
    return [lesson for lesson in lessons if lesson is not None]


def parse_lesson(chapter_id: str, text: str) -> Lesson:
    parts: list[str | Example | Quiz] = []
    position = 0
    quizzes = 0
    for match in BLOCK.finditer(text):
        _add_text(parts, text[position : match.start()])
        if match["quiz"] is not None:
            quizzes += 1
            parts.append(_parse_quiz(match["quiz"], f"{chapter_id} quiz {quizzes}"))
        else:
            parts.append(Example(code=match["code"].rstrip(), output=match["output"]))
        position = match.end()
    _add_text(parts, text[position:])
    if not any(isinstance(p, str) for p in parts):
        raise CatalogError(f"{chapter_id}: lesson has no text")
    return Lesson(chapter=chapter_id, parts=tuple(parts))


def _add_text(parts: list[str | Example | Quiz], text: str) -> None:
    if text.strip():
        parts.append(text.strip())


def _parse_quiz(source: str, where: str) -> Quiz:
    try:
        data: Any = yaml.safe_load(source)
    except yaml.YAMLError as exc:
        raise CatalogError(f"{where}: invalid YAML: {exc}") from exc
    if isinstance(data, dict) and "code" not in data:
        data = {**data, "code": ""}
    _check_fields(data, QUIZ_REQUIRED | QUIZ_OPTIONAL, where)

    kind = data["kind"]
    if kind not in QUIZ_KINDS:
        raise CatalogError(f"{where}: kind must be one of {sorted(QUIZ_KINDS)}")
    code = data["code"]
    if not isinstance(code, str) or (kind == "output" and not code.strip()):
        raise CatalogError(f"{where}: an output quiz needs code")
    options = data["options"]
    if not isinstance(options, list) or not MIN_OPTIONS <= len(options) <= MAX_OPTIONS:
        raise CatalogError(f"{where}: needs {MIN_OPTIONS}..{MAX_OPTIONS} options")
    # YAML turns options like 7 or true into numbers / booleans; show them as written.
    texts = tuple(str(o).lower() if isinstance(o, bool) else str(o) for o in options)
    if len(set(texts)) != len(texts):
        raise CatalogError(f"{where}: duplicate options")
    answer = data["answer"]  # 1-based in the file, like "option 2"
    if not isinstance(answer, int) or isinstance(answer, bool) or not 1 <= answer <= len(texts):
        raise CatalogError(f"{where}: answer must be an option number 1..{len(texts)}")

    return Quiz(
        kind=kind,
        question=_non_empty_str(data["question"], f"{where}.question"),
        code=code.rstrip(),
        options=texts,
        answer=answer - 1,
        explanation=_non_empty_str(data["explanation"], f"{where}.explanation"),
    )
