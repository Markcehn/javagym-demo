"""Read-only access to the exercise collection in exercises/."""

from catalog.loader import (
    SOLUTION_FILE,
    STARTER_FILE,
    TEST_FILE,
    CatalogError,
    ExerciseNotFound,
    exercises_root,
    get_exercise,
    list_chapters,
    list_exercises,
    list_hidden,
    list_lectures,
    scan_exercises,
)
from catalog.lessons import get_lesson, list_lessons
from catalog.models import CatalogScan, Chapter, Example, Exercise, HiddenExercise, Lecture, Lesson, Quiz, Requirement

__all__ = [
    "SOLUTION_FILE",
    "STARTER_FILE",
    "TEST_FILE",
    "CatalogError",
    "CatalogScan",
    "Chapter",
    "Example",
    "Exercise",
    "ExerciseNotFound",
    "HiddenExercise",
    "Lecture",
    "Lesson",
    "Quiz",
    "Requirement",
    "exercises_root",
    "get_exercise",
    "get_lesson",
    "list_chapters",
    "list_exercises",
    "list_hidden",
    "list_lectures",
    "list_lessons",
    "scan_exercises",
]
