"""Data types exposed by the catalog."""

from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class Chapter:
    id: str
    title: str
    order: int
    description: str
    course: str  # which course teaches it: "FoP", "ItI" or "both"
    midterm: bool  # in the range of the FoP midterm (supervised exercise 1)
    lecture: int  # the earliest lecture (ItI Lnn / FoP Wnn) that teaches it


@dataclass(frozen=True)
class Lecture:
    """One lecture week; the sidebar groups chapters by it."""

    number: int
    title: str


@dataclass(frozen=True)
class Requirement:
    """One item of the checklist shown to the user, backed by one or more test methods."""

    text: str
    tests: tuple[str, ...]  # test method names in SolutionTest.java


@dataclass(frozen=True)
class Exercise:
    """Everything the UI may show about an exercise.

    The reference solution and the tests are deliberately not included;
    they stay on disk under `path` and are only read by the judge.
    """

    id: str
    title: str
    chapter: str
    order: int
    difficulty: int
    topics: tuple[str, ...]
    version: int
    task_md: str
    starter_code: str
    hints: tuple[str, ...]
    requirements: tuple[Requirement, ...]
    path: Path
    source: str | None = None  # course exercises only, e.g. "📘 ItI 第 2 讲 练习 3"
    private: bool = False  # True for exercises/course/: left out of a public release
    position: int = 0  # 1-based number shown in the UI; set by the loader


@dataclass(frozen=True)
class HiddenExercise:
    """An original exercise hidden from the lists (listed in exercises/course/hidden.yaml)."""

    id: str
    reason: str  # "superseded" (a course exercise covers it) or "out-of-scope"
    by: tuple[str, ...]  # the course exercises that replace it; empty for out-of-scope
    note: str  # why, in Chinese


@dataclass(frozen=True)
class CatalogScan:
    """Result of a lenient scan: the valid exercises plus the folders that failed validation."""

    exercises: tuple[Exercise, ...]
    broken: tuple[str, ...]  # folder names only, never paths: safe to show in the UI
    hidden: tuple[str, ...] = ()  # ids left out of `exercises` because of hidden.yaml


@dataclass(frozen=True)
class Quiz:
    """A small multiple-choice check inside a lesson.

    kind "choice" asks a question; kind "output" asks what `code` prints,
    and its correct option must equal the program's real output (checked by the tests).
    """

    kind: str  # "choice" or "output"
    question: str
    code: str  # Java code shown above the options; may be empty for "choice"
    options: tuple[str, ...]
    answer: int  # index into options, 0-based
    explanation: str


@dataclass(frozen=True)
class Example:
    """A full program in a lesson with its output; the page reveals the output on request."""

    code: str
    output: str


@dataclass(frozen=True)
class Lesson:
    """The explanation page of one chapter: Markdown text interleaved with examples and quizzes."""

    chapter: str
    parts: tuple[str | Example | Quiz, ...]  # str = Markdown
