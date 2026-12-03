"""Load and validate exercises according to exercises/README.md."""

from __future__ import annotations

import logging
import os
import re
from pathlib import Path
from typing import Any

import yaml

from dataclasses import replace

from catalog.models import CatalogScan, Chapter, Exercise, HiddenExercise, Lecture, Requirement

logger = logging.getLogger(__name__)

PROJECT_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_ROOT = PROJECT_ROOT / "exercises"

CHAPTERS_FILE = "chapters.yaml"
LECTURES_FILE = "lectures.yaml"
TASK_FILE = "task.md"
STARTER_FILE = "starter/Solution.java"
SOLUTION_FILE = "solution/Solution.java"
TEST_FILE = "SolutionTest.java"
HINTS_FILE = "hints.md"
META_FILE = "meta.yaml"
LESSONS_DIR = "lessons"  # exercises/lessons/chNN.md, read by catalog/lessons.py
# Private course material (exercises based on the courses' own tasks), kept apart so that a
# public release can leave out the whole folder. It holds exercise folders, lessons/chNN.md
# supplements and hidden.yaml (original exercises hidden from the lists).
COURSE_DIR = "course"
HIDDEN_FILE = "hidden.yaml"
ORDER_FILE = "order.yaml"  # optional display order per chapter
REQUIRED_FILES = frozenset(
    {TASK_FILE, STARTER_FILE, SOLUTION_FILE, TEST_FILE, HINTS_FILE, META_FILE}
)

META_FIELDS = frozenset(
    {"id", "title", "chapter", "order", "difficulty", "topics", "version", "requirements"}
)
COURSE_META_FIELDS = META_FIELDS | {"source", "private"}
REQUIREMENT_FIELDS = frozenset({"text", "tests"})
HIDDEN_FIELDS = frozenset({"id", "reason", "by", "note"})
HIDDEN_REASONS = frozenset({"superseded", "out-of-scope"})
CHAPTER_FIELDS = frozenset({"id", "title", "order", "description", "course", "midterm", "lecture"})
LECTURE_FIELDS = frozenset({"number", "title"})
COURSES = frozenset({"FoP", "ItI", "both"})
EXERCISE_ID = re.compile(r"^(ch\d{2})-(\d{2})-[a-z0-9]+(?:-[a-z0-9]+)*$")
CHAPTER_ID = re.compile(r"^ch\d{2}$")
HINT_HEADING = re.compile(r"^## 提示 (\d+)[ \t]*$", re.MULTILINE)
HINT_COUNT = 3
MAX_TOPICS = 4
MIN_REQUIREMENTS = 3
MAX_REQUIREMENTS = 5
JAVA_IDENTIFIER = re.compile(r"^[A-Za-z_$][A-Za-z0-9_$]*$")


class CatalogError(Exception):
    """The exercise collection is malformed."""


class ExerciseNotFound(CatalogError):
    """No exercise with the requested id exists."""


def exercises_root() -> Path:
    return Path(os.environ.get("JAVA_GYM_EXERCISES_DIR", DEFAULT_ROOT))


def list_chapters(root: Path | None = None) -> list[Chapter]:
    root = root or exercises_root()
    path = root / CHAPTERS_FILE
    data = _load_yaml(path, CHAPTERS_FILE)
    if not isinstance(data, list) or not data:
        raise CatalogError(f"{path}: expected a non-empty list of chapters")

    chapters: list[Chapter] = []
    for entry in data:
        _check_fields(entry, CHAPTER_FIELDS, f"{CHAPTERS_FILE} entry")
        chapter_id = entry["id"]
        if not isinstance(chapter_id, str) or not CHAPTER_ID.match(chapter_id):
            raise CatalogError(f"{CHAPTERS_FILE}: invalid chapter id {chapter_id!r}")
        if not _is_int(entry["order"]):
            raise CatalogError(f"{CHAPTERS_FILE}: order of {chapter_id} must be an integer")
        if entry["course"] not in COURSES:
            raise CatalogError(f"{CHAPTERS_FILE}: course of {chapter_id} must be one of {sorted(COURSES)}")
        if not isinstance(entry["midterm"], bool):
            raise CatalogError(f"{CHAPTERS_FILE}: midterm of {chapter_id} must be true or false")
        if not _is_int(entry["lecture"]) or entry["lecture"] < 1:
            raise CatalogError(f"{CHAPTERS_FILE}: lecture of {chapter_id} must be a positive integer")
        chapters.append(
            Chapter(
                id=chapter_id,
                title=_non_empty_str(entry["title"], f"{chapter_id}.title"),
                order=entry["order"],
                description=_non_empty_str(entry["description"], f"{chapter_id}.description"),
                course=entry["course"],
                midterm=entry["midterm"],
                lecture=entry["lecture"],
            )
        )

    ids = [c.id for c in chapters]
    if len(ids) != len(set(ids)):
        raise CatalogError(f"{CHAPTERS_FILE}: duplicate chapter ids")
    return sorted(chapters, key=lambda c: c.order)


def list_lectures(root: Path | None = None) -> list[Lecture]:
    """Lecture titles from lectures.yaml, sorted by number."""
    path = (root or exercises_root()) / LECTURES_FILE
    data = _load_yaml(path, LECTURES_FILE)
    if not isinstance(data, list) or not data:
        raise CatalogError(f"{path}: expected a non-empty list of lectures")
    lectures: list[Lecture] = []
    for entry in data:
        _check_fields(entry, LECTURE_FIELDS, f"{LECTURES_FILE} entry")
        if not _is_int(entry["number"]) or entry["number"] < 1:
            raise CatalogError(f"{LECTURES_FILE}: invalid lecture number {entry['number']!r}")
        title = _non_empty_str(entry["title"], f"lecture {entry['number']}.title")
        lectures.append(Lecture(number=entry["number"], title=title))
    if len({l.number for l in lectures}) != len(lectures):
        raise CatalogError(f"{LECTURES_FILE}: duplicate lecture numbers")
    return sorted(lectures, key=lambda l: l.number)


def list_exercises(chapter_id: str | None = None, root: Path | None = None) -> list[Exercise]:
    """Strict: any malformed exercise raises CatalogError (used by `judge check`)."""
    root = root or exercises_root()
    chapters = {c.id: c for c in list_chapters(root)}
    exercises = [_load_exercise(folder, chapters.keys()) for folder in _exercise_folders(root)]
    hidden = list_hidden(root)
    unknown = hidden.keys() - {e.id for e in exercises}
    if unknown:
        raise CatalogError(f"{HIDDEN_FILE}: unknown exercises: {', '.join(sorted(unknown))}")
    for entry in hidden.values():
        if entry.reason == "superseded" and not set(entry.by) <= {e.id for e in exercises if e.private}:
            raise CatalogError(f"{HIDDEN_FILE}: {entry.id}: 'by' must name course exercises")
    by_id = {e.id: e for e in exercises}
    for chapter, ids in _display_order(root).items():
        wrong = [i for i in ids if i not in by_id or by_id[i].chapter != chapter]
        if wrong:
            raise CatalogError(f"{ORDER_FILE}: {chapter}: not exercises of this chapter: {', '.join(wrong)}")
    if chapter_id is not None:
        exercises = [e for e in exercises if e.chapter == chapter_id]
    return _sorted(exercises, chapters, root)


def scan_exercises(root: Path | None = None) -> CatalogScan:
    """Lenient: skip malformed exercises and report their folder names (used by the UI).

    A malformed chapters.yaml still raises CatalogError, since nothing can be shown without it.
    Exercises listed in hidden.yaml are left out (their ids go to `hidden`); the others are
    numbered 1, 2, ... within their chapter (`position`).
    """
    root = root or exercises_root()
    chapters = {c.id: c for c in list_chapters(root)}
    hidden = list_hidden(root)  # a malformed hidden.yaml raises: better than showing everything
    exercises: list[Exercise] = []
    broken: list[str] = []
    for folder in _exercise_folders(root):
        try:
            exercise = _load_exercise(folder, chapters.keys())
        except CatalogError as exc:
            logger.warning("skipping malformed exercise: %s", exc)
            broken.append(folder.name)
            continue
        if exercise.id not in hidden:
            exercises.append(exercise)
    numbered: list[Exercise] = []
    for exercise in _sorted(exercises, chapters, root):
        previous = numbered[-1] if numbered else None
        same = previous is not None and previous.chapter == exercise.chapter
        numbered.append(replace(exercise, position=previous.position + 1 if same else 1))
    return CatalogScan(
        exercises=tuple(numbered),
        broken=tuple(broken),
        hidden=tuple(sorted(hidden.keys())),
    )


def list_hidden(root: Path | None = None) -> dict[str, HiddenExercise]:
    """Entries of course/hidden.yaml by exercise id; no file → nothing hidden."""
    path = (root or exercises_root()) / COURSE_DIR / HIDDEN_FILE
    if not path.is_file():
        return {}
    data = _load_yaml(path, HIDDEN_FILE)
    if not isinstance(data, list):
        raise CatalogError(f"{HIDDEN_FILE}: expected a list")
    hidden: dict[str, HiddenExercise] = {}
    for entry in data:
        _check_fields(entry, HIDDEN_FIELDS, f"{HIDDEN_FILE} entry")
        exercise_id = entry["id"]
        if not isinstance(exercise_id, str) or not EXERCISE_ID.match(exercise_id):
            raise CatalogError(f"{HIDDEN_FILE}: invalid exercise id {exercise_id!r}")
        if exercise_id in hidden:
            raise CatalogError(f"{HIDDEN_FILE}: {exercise_id} listed twice")
        if entry["reason"] not in HIDDEN_REASONS:
            raise CatalogError(f"{HIDDEN_FILE}: {exercise_id}: reason must be one of {sorted(HIDDEN_REASONS)}")
        by = entry["by"]
        if not isinstance(by, list) or not all(isinstance(b, str) for b in by):
            raise CatalogError(f"{HIDDEN_FILE}: {exercise_id}: 'by' must be a list of ids")
        if (entry["reason"] == "superseded") != bool(by):
            raise CatalogError(f"{HIDDEN_FILE}: {exercise_id}: 'by' is required exactly for superseded")
        hidden[exercise_id] = HiddenExercise(
            id=exercise_id,
            reason=entry["reason"],
            by=tuple(by),
            note=_non_empty_str(entry["note"], f"{HIDDEN_FILE}: {exercise_id}.note"),
        )
    return hidden


def _exercise_folders(root: Path) -> list[Path]:
    """Original exercises in `root`, then course exercises in `root/course`."""
    folders = _subfolders(root, skip={LESSONS_DIR, COURSE_DIR})
    if (root / COURSE_DIR).is_dir():
        folders += _subfolders(root / COURSE_DIR, skip={LESSONS_DIR})
    names = [f.name for f in folders]
    duplicates = {n for n in names if names.count(n) > 1}
    if duplicates:
        raise CatalogError(f"exercise ids used twice: {', '.join(sorted(duplicates))}")
    return folders


def _subfolders(folder: Path, skip: set[str]) -> list[Path]:
    return [
        f
        for f in sorted(folder.iterdir())
        if f.is_dir() and not f.name.startswith(".") and f.name not in skip
    ]


def _sorted(exercises: list[Exercise], chapters: dict[str, Chapter], root: Path) -> list[Exercise]:
    """Chapter order, then the chapter's list in course/order.yaml, then the remaining ones by order."""
    rank = {i: n for ids in _display_order(root).values() for n, i in enumerate(ids)}
    return sorted(
        exercises,
        key=lambda e: (chapters[e.chapter].order, rank.get(e.id, len(rank)), e.order),
    )


def _display_order(root: Path) -> dict[str, list[str]]:
    """course/order.yaml: {chapter id: [exercise ids in display order]}; no file → {}."""
    path = root / COURSE_DIR / ORDER_FILE
    if not path.is_file():
        return {}
    data = _load_yaml(path, ORDER_FILE)
    if not isinstance(data, dict):
        raise CatalogError(f"{ORDER_FILE}: expected a mapping of chapter id to a list of exercise ids")
    for chapter, ids in data.items():
        if not isinstance(ids, list) or not all(isinstance(i, str) for i in ids) or len(set(ids)) != len(ids):
            raise CatalogError(f"{ORDER_FILE}: {chapter} must be a list of distinct exercise ids")
    return data


def get_exercise(exercise_id: str, root: Path | None = None) -> Exercise:
    root = root or exercises_root()
    # Validating the id first also rules out path tricks such as "../x".
    if not EXERCISE_ID.match(exercise_id):
        raise ExerciseNotFound(f"invalid exercise id {exercise_id!r}")
    folder = root / exercise_id
    if not folder.is_dir():
        folder = root / COURSE_DIR / exercise_id
    if not folder.is_dir():
        raise ExerciseNotFound(f"exercise {exercise_id!r} does not exist")
    chapter_ids = {c.id for c in list_chapters(root)}
    return _load_exercise(folder, chapter_ids)


def _load_exercise(folder: Path, chapter_ids: Any) -> Exercise:
    name = folder.name
    match = EXERCISE_ID.match(name)
    if not match:
        raise CatalogError(f"{name}: folder name is not a valid exercise id")

    files = {p.relative_to(folder).as_posix() for p in folder.rglob("*") if p.is_file()}
    missing = REQUIRED_FILES - files
    extra = files - REQUIRED_FILES
    if missing:
        raise CatalogError(f"{name}: missing files: {', '.join(sorted(missing))}")
    if extra:
        raise CatalogError(f"{name}: unexpected files: {', '.join(sorted(extra))}")

    meta = _load_yaml(folder / META_FILE, f"{name}/{META_FILE}")
    private = folder.parent.name == COURSE_DIR
    _check_fields(meta, COURSE_META_FIELDS if private else META_FIELDS, f"{name}/{META_FILE}")
    if private and meta["private"] is not True:
        raise CatalogError(f"{name}: course exercises must have private: true")
    if meta["id"] != name:
        raise CatalogError(f"{name}: meta id {meta['id']!r} does not match folder name")
    if meta["chapter"] != match.group(1):
        raise CatalogError(f"{name}: meta chapter {meta['chapter']!r} does not match id prefix")
    if meta["chapter"] not in chapter_ids:
        raise CatalogError(f"{name}: chapter {meta['chapter']!r} is not in {CHAPTERS_FILE}")
    if not _is_int(meta["order"]) or meta["order"] != int(match.group(2)):
        raise CatalogError(f"{name}: meta order must equal {int(match.group(2))}")
    if not _is_int(meta["difficulty"]) or not 1 <= meta["difficulty"] <= 3:
        raise CatalogError(f"{name}: difficulty must be 1, 2 or 3")
    if not _is_int(meta["version"]) or meta["version"] < 1:
        raise CatalogError(f"{name}: version must be a positive integer")
    topics = meta["topics"]
    if (
        not isinstance(topics, list)
        or not 1 <= len(topics) <= MAX_TOPICS
        or not all(isinstance(t, str) and t.strip() for t in topics)
    ):
        raise CatalogError(f"{name}: topics must be a list of 1 to {MAX_TOPICS} strings")

    return Exercise(
        id=name,
        title=_non_empty_str(meta["title"], f"{name}.title"),
        chapter=meta["chapter"],
        order=meta["order"],
        difficulty=meta["difficulty"],
        topics=tuple(topics),
        version=meta["version"],
        task_md=_read(folder / TASK_FILE, f"{name}/{TASK_FILE}"),
        starter_code=_read(folder / STARTER_FILE, f"{name}/{STARTER_FILE}"),
        hints=_parse_hints(_read(folder / HINTS_FILE, f"{name}/{HINTS_FILE}"), name),
        requirements=_parse_requirements(
            meta["requirements"], _read(folder / TEST_FILE, f"{name}/{TEST_FILE}"), name
        ),
        path=folder,
        source=_non_empty_str(meta["source"], f"{name}.source") if private else None,
        private=private,
        position=meta["order"],
    )


def _parse_hints(text: str, name: str) -> tuple[str, ...]:
    # split() yields [preamble, "1", body1, "2", body2, ...]
    parts = HINT_HEADING.split(text)
    if parts[0].strip():
        raise CatalogError(f"{name}/{HINTS_FILE}: text before the first hint heading")
    numbers = parts[1::2]
    bodies = [body.strip() for body in parts[2::2]]
    expected = [str(i) for i in range(1, HINT_COUNT + 1)]
    if numbers != expected:
        raise CatalogError(f"{name}/{HINTS_FILE}: expected headings 提示 1..{HINT_COUNT} in order")
    if not all(bodies):
        raise CatalogError(f"{name}/{HINTS_FILE}: every hint must have content")
    return tuple(bodies)


def _parse_requirements(data: Any, test_source: str, name: str) -> tuple[Requirement, ...]:
    where = f"{name}/{META_FILE}: requirements"
    if not isinstance(data, list) or not MIN_REQUIREMENTS <= len(data) <= MAX_REQUIREMENTS:
        raise CatalogError(f"{where} must be a list of {MIN_REQUIREMENTS} to {MAX_REQUIREMENTS} items")
    requirements: list[Requirement] = []
    seen: set[str] = set()
    for entry in data:
        _check_fields(entry, REQUIREMENT_FIELDS, where)
        tests = entry["tests"]
        if not isinstance(tests, list) or not tests:
            raise CatalogError(f"{where}: tests must be a non-empty list of method names")
        for method in tests:
            if not isinstance(method, str) or not JAVA_IDENTIFIER.match(method):
                raise CatalogError(f"{where}: invalid test method name {method!r}")
            if method in seen:
                raise CatalogError(f"{where}: test {method} is listed more than once")
            # A cheap source check; `judge check` verifies against the tests that actually ran.
            if not re.search(rf"\bvoid\s+{re.escape(method)}\s*\(", test_source):
                raise CatalogError(f"{where}: test method {method} not found in {TEST_FILE}")
            seen.add(method)
        requirements.append(
            Requirement(text=_non_empty_str(entry["text"], f"{where}.text"), tests=tuple(tests))
        )
    return tuple(requirements)


def _load_yaml(path: Path, label: str) -> Any:
    if not path.is_file():
        raise CatalogError(f"{path} not found")
    try:
        return yaml.safe_load(_read(path, label))
    except yaml.YAMLError as exc:
        raise CatalogError(f"{path}: invalid YAML: {exc}") from exc


def _check_fields(data: Any, fields: frozenset[str], where: str) -> None:
    if not isinstance(data, dict):
        raise CatalogError(f"{where}: expected a mapping")
    missing = fields - data.keys()
    extra = data.keys() - fields
    if missing:
        raise CatalogError(f"{where}: missing fields: {', '.join(sorted(missing))}")
    if extra:
        raise CatalogError(f"{where}: unexpected fields: {', '.join(sorted(map(str, extra)))}")


def _non_empty_str(value: Any, where: str) -> str:
    if not isinstance(value, str) or not value.strip():
        raise CatalogError(f"{where} must be a non-empty string")
    return value


def _is_int(value: Any) -> bool:
    return isinstance(value, int) and not isinstance(value, bool)


def _read(path: Path, label: str) -> str:
    """Read a UTF-8 file; `label` names it in errors, e.g. "ch01-01-x/starter/Solution.java"."""
    try:
        return path.read_text(encoding="utf-8")
    except UnicodeDecodeError as exc:
        raise CatalogError(f"{label}: not valid UTF-8") from exc
