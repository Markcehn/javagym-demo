"""Tests for the catalog: the real exercise collection is valid, malformed ones are rejected."""

from __future__ import annotations

import shutil
from collections.abc import Callable
from pathlib import Path

import pytest

import catalog

SAMPLE = "ch01-01-coin-jar"


def test_real_collection_is_valid() -> None:
    chapters = catalog.list_chapters()
    exercises = catalog.list_exercises()

    assert chapters and exercises
    assert len({e.id for e in exercises}) == len(exercises)
    chapter_ids = {c.id for c in chapters}
    for exercise in exercises:
        assert exercise.chapter in chapter_ids
        assert len(exercise.hints) == 3
        assert "public class Solution" in exercise.starter_code


def test_get_exercise_reads_all_fields() -> None:
    exercise = catalog.get_exercise(SAMPLE)

    assert exercise.title == "存钱罐"
    assert exercise.chapter == "ch01"
    assert exercise.difficulty == 1
    assert exercise.topics == ("变量", "算术运算")
    assert exercise.task_md.startswith("# 存钱罐")
    assert exercise.hints[0].startswith("先把每种硬币")
    assert [r.tests for r in exercise.requirements][0] == ("example", "mixed")


def test_filter_by_chapter() -> None:
    assert catalog.list_exercises("ch01")
    assert catalog.list_exercises("ch99") == []


@pytest.mark.parametrize("exercise_id", ["ch99-01-missing", "../docs", "ch01-01-coin-jar/.."])
def test_unknown_or_invalid_id(exercise_id: str) -> None:
    with pytest.raises(catalog.ExerciseNotFound):
        catalog.get_exercise(exercise_id)


def _replace_in(name: str, old: str, new: str) -> Callable[[Path], None]:
    def mutate(folder: Path) -> None:
        path = folder / name
        text = path.read_text(encoding="utf-8")
        assert old in text
        path.write_text(text.replace(old, new), encoding="utf-8")

    return mutate


def _remove_requirements(*methods: str) -> Callable[[Path], None]:
    def mutate(folder: Path) -> None:
        path = folder / "meta.yaml"
        lines = path.read_text(encoding="utf-8").splitlines(keepends=True)
        # Each requirement is a "- text:" line followed by its "tests:" line.
        drop = {i for i, line in enumerate(lines) for m in methods if line.strip() == f"tests: [{m}]"}
        drop |= {i - 1 for i in drop}
        path.write_text("".join(l for i, l in enumerate(lines) if i not in drop), encoding="utf-8")

    return mutate


def _rename_chapter(folder: Path) -> None:
    # Edits chapters.yaml (next to the exercise folders), not the exercise itself.
    _replace_in("chapters.yaml", "id: ch01\n", "id: ch99\n")(folder.parent)


# Each expected message is specific to one check, so a test cannot pass
# because a different check happened to fire.
MUTATIONS: dict[str, tuple[Callable[[Path], None], str]] = {
    "missing starter": (
        lambda f: (f / "starter/Solution.java").unlink(),
        "missing files: starter/Solution.java",
    ),
    "extra file": (lambda f: (f / "notes.txt").write_text("x"), "unexpected files: notes.txt"),
    "old Starter.java layout": (
        lambda f: (f / "starter/Solution.java").rename(f / "Starter.java"),
        "missing files: starter/Solution.java",
    ),
    "id mismatch": (
        _replace_in("meta.yaml", "id: ch01-01-coin-jar", "id: ch01-01-other"),
        "does not match folder name",
    ),
    "chapter mismatches id": (
        _replace_in("meta.yaml", "chapter: ch01", "chapter: ch02"),
        "does not match id prefix",
    ),
    "chapter not in chapters.yaml": (_rename_chapter, "is not in chapters.yaml"),
    "unknown course": (
        lambda f: _replace_in("chapters.yaml", "course: both", "course: Math")(f.parent),
        "course of ch01 must be one of",
    ),
    "midterm not a boolean": (
        lambda f: _replace_in("chapters.yaml", "midterm: true", "midterm: maybe")(f.parent),
        "midterm of ch01 must be true or false",
    ),
    "lecture not a positive integer": (
        lambda f: _replace_in("chapters.yaml", "lecture: 1", "lecture: 0")(f.parent),
        "lecture of ch01 must be a positive integer",
    ),
    "wrong order": (_replace_in("meta.yaml", "order: 1", "order: 2"), "order must equal 1"),
    "bad difficulty": (
        _replace_in("meta.yaml", "difficulty: 1", "difficulty: 5"),
        "difficulty must be 1, 2 or 3",
    ),
    "extra meta field": (
        _replace_in("meta.yaml", "version: 1", "version: 1\nauthor: x"),
        "unexpected fields: author",
    ),
    "too few requirements": (
        _remove_requirements("empty", "maximum"),
        "requirements must be a list of 3 to 5 items",
    ),
    "requirement names unknown test": (
        _replace_in("meta.yaml", "tests: [empty]", "tests: [emptyJar]"),
        "test method emptyJar not found in SolutionTest.java",
    ),
    "test in two requirements": (
        _replace_in("meta.yaml", "tests: [empty]", "tests: [empty, example]"),
        "test example is listed more than once",
    ),
    "only two hints": (_replace_in("hints.md", "## 提示 3", "## 备注"), "expected headings"),
    "hints out of order": (_replace_in("hints.md", "## 提示 2", "## 提示 4"), "expected headings"),
    "task.md not UTF-8": (
        lambda f: (f / "task.md").write_bytes("# 存钱罐".encode("gbk")),
        "ch01-01-coin-jar/task.md: not valid UTF-8",
    ),
    "starter not UTF-8": (
        lambda f: (f / "starter/Solution.java").write_bytes("// 存钱罐".encode("gbk")),
        "ch01-01-coin-jar/starter/Solution.java: not valid UTF-8",
    ),
}


@pytest.mark.parametrize("mutation", MUTATIONS.keys())
def test_malformed_exercise_is_rejected(mutation: str, tmp_path: Path) -> None:
    root = tmp_path / "exercises"
    shutil.copytree(catalog.exercises_root(), root)
    mutate, expected = MUTATIONS[mutation]
    mutate(root / SAMPLE)

    with pytest.raises(catalog.CatalogError, match=expected):
        catalog.get_exercise(SAMPLE, root=root)


def test_scan_skips_malformed_exercise(tmp_path: Path) -> None:
    root = tmp_path / "exercises"
    shutil.copytree(catalog.exercises_root(), root)
    broken = "ch01-99-broken-copy"
    valid = sorted(e.id for e in catalog.scan_exercises(root).exercises)
    shutil.copytree(root / SAMPLE, root / broken)
    (root / broken / "hints.md").unlink()

    with pytest.raises(catalog.CatalogError):
        catalog.list_exercises(root=root)  # strict mode still refuses
    scan = catalog.scan_exercises(root)

    assert sorted(e.id for e in scan.exercises) == valid
    assert scan.broken == (broken,)


def test_every_chapter_lecture_has_a_title() -> None:
    lectures = {l.number for l in catalog.list_lectures()}
    assert {c.lecture for c in catalog.list_chapters()} <= lectures


def test_malformed_lectures_rejected(tmp_path: Path) -> None:
    (tmp_path / "lectures.yaml").write_text("- number: 1\n  title: A\n- number: 1\n  title: B\n")
    with pytest.raises(catalog.CatalogError, match="duplicate lecture numbers"):
        catalog.list_lectures(tmp_path)
    (tmp_path / "lectures.yaml").write_text("- number: x\n  title: A\n")
    with pytest.raises(catalog.CatalogError, match="invalid lecture number"):
        catalog.list_lectures(tmp_path)


COURSE_COPY = "ch01-41-coin-jar-course"


def _with_course_copy(tmp_path: Path) -> Path:
    """A copy of the collection with SAMPLE also copied into course/ as a course exercise."""
    root = tmp_path / "exercises"
    shutil.copytree(catalog.exercises_root(), root)
    target = root / "course" / COURSE_COPY
    shutil.copytree(root / SAMPLE, target)
    meta = (target / "meta.yaml").read_text(encoding="utf-8")
    meta = meta.replace(f"id: {SAMPLE}", f"id: {COURSE_COPY}").replace("order: 1\n", "order: 41\n")
    meta += "source: 📘 ItI 第 1 讲 练习 1\nprivate: true\n"
    (target / "meta.yaml").write_text(meta, encoding="utf-8")
    return root


def test_course_exercise_is_loaded_as_private(tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    exercise = catalog.get_exercise(COURSE_COPY, root=root)
    assert exercise.private and exercise.source == "📘 ItI 第 1 讲 练习 1"
    assert COURSE_COPY in {e.id for e in catalog.list_exercises(root=root)}
    assert not catalog.get_exercise(SAMPLE, root=root).private


def test_course_exercise_needs_private_flag(tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    meta = root / "course" / COURSE_COPY / "meta.yaml"
    meta.write_text(meta.read_text(encoding="utf-8").replace("private: true", "private: false"), encoding="utf-8")
    with pytest.raises(catalog.CatalogError, match="private: true"):
        catalog.get_exercise(COURSE_COPY, root=root)


def test_hidden_exercises_are_left_out_of_the_scan(tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    (root / "course" / "hidden.yaml").write_text(
        f"- id: {SAMPLE}\n  reason: superseded\n  by: [{COURSE_COPY}]\n  note: 同一技能\n",
        encoding="utf-8",
    )
    scan = catalog.scan_exercises(root)
    ids = [e.id for e in scan.exercises]
    assert SAMPLE not in ids and COURSE_COPY in ids and scan.hidden == (SAMPLE,)
    ch01 = [e for e in scan.exercises if e.chapter == "ch01"]
    assert [e.position for e in ch01] == list(range(1, len(ch01) + 1))
    assert catalog.get_exercise(SAMPLE, root=root).id == SAMPLE  # still judged, records kept
    assert SAMPLE in {e.id for e in catalog.list_exercises(root=root)}


@pytest.mark.parametrize(
    ("entry", "expected"),
    [
        ("- id: ch01-77-nope\n  reason: out-of-scope\n  by: []\n  note: x\n", "unknown exercises"),
        (f"- id: {SAMPLE}\n  reason: superseded\n  by: []\n  note: x\n", "exactly for superseded"),
        (f"- id: {SAMPLE}\n  reason: boring\n  by: []\n  note: x\n", "reason must be"),
        (f"- id: {SAMPLE}\n  reason: superseded\n  by: [ch01-02-heartbeat-counter]\n  note: x\n", "course exercises"),
    ],
)
def test_malformed_hidden_list_rejected(entry: str, expected: str, tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    (root / "course" / "hidden.yaml").write_text(entry, encoding="utf-8")
    with pytest.raises(catalog.CatalogError, match=expected):
        catalog.list_exercises(root=root)


def test_order_file_sets_the_display_order(tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    (root / "course" / "order.yaml").write_text(f"ch01: [{COURSE_COPY}, ch01-03-shelf-code]\n", encoding="utf-8")
    ch01 = [e.id for e in catalog.scan_exercises(root).exercises if e.chapter == "ch01"]
    assert ch01[:2] == [COURSE_COPY, "ch01-03-shelf-code"]
    assert ch01[2:] == sorted(ch01[2:])  # the rest by order
    assert [e.id for e in catalog.list_exercises("ch01", root=root)] == ch01


def test_order_file_rejects_foreign_ids(tmp_path: Path) -> None:
    root = _with_course_copy(tmp_path)
    (root / "course" / "order.yaml").write_text("ch01: [ch02-01-egg-cartons]\n", encoding="utf-8")
    with pytest.raises(catalog.CatalogError, match="not exercises of this chapter"):
        catalog.list_exercises(root=root)
