"""Command line: `python -m judge run <id> <file>` and `python -m judge check <id>... | --all`."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

import catalog
from judge.result import JudgeResult, JudgeStatus
from judge.runner import run_submission

MIN_TESTS = 4


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="python -m judge")
    sub = parser.add_subparsers(dest="command", required=True)

    run = sub.add_parser("run", help="judge one source file")
    run.add_argument("exercise_id")
    run.add_argument("file", type=Path)

    check = sub.add_parser("check", help="solution must pass, starter must fail")
    check.add_argument("exercise_ids", nargs="*")
    check.add_argument("--all", action="store_true")

    args = parser.parse_args(argv)
    if args.command == "run":
        return _run(args.exercise_id, args.file)
    if args.all == bool(args.exercise_ids):
        parser.error("check: give exercise ids or --all (not both)")
    ids = [e.id for e in catalog.list_exercises()] if args.all else args.exercise_ids
    return _check(ids)


def _run(exercise_id: str, file: Path) -> int:
    result = run_submission(exercise_id, file.read_text(encoding="utf-8"))
    _print_result(result)
    return 0 if result.status is JudgeStatus.PASSED else 1


def _check(exercise_ids: list[str]) -> int:
    failures = 0
    for exercise_id in exercise_ids:
        try:
            exercise = catalog.get_exercise(exercise_id)
        except catalog.CatalogError as exc:
            print(f"{exercise_id}: INVALID  {exc}")
            failures += 1
            continue

        solution = run_submission(exercise_id, _read(exercise.path / catalog.SOLUTION_FILE))
        starter = run_submission(exercise_id, exercise.starter_code)
        problems = []
        if solution.status is not JudgeStatus.PASSED:
            problems.append(f"solution is {solution.status.value}, expected passed")
        if solution.tests_total < MIN_TESTS:
            problems.append(f"only {solution.tests_total} tests, need at least {MIN_TESTS}")
        if starter.status is not JudgeStatus.FAILED:
            problems.append(f"starter is {starter.status.value}, expected failed")
        problems += _requirement_problems(exercise, solution)

        verdict = "OK" if not problems else "FAIL"
        print(
            f"{exercise_id}: {verdict}  "
            f"solution {solution.status.value} (passed {solution.tests_passed}/{solution.tests_total}), "
            f"starter {starter.status.value} (passed {starter.tests_passed}/{starter.tests_total})"
        )
        for problem in problems:
            print(f"  - {problem}")
        for label, result in (("solution", solution), ("starter", starter)):
            if result.status not in (JudgeStatus.PASSED, JudgeStatus.FAILED):
                print(f"  [{label}] {result.message}")
                if result.compile_output:
                    print(_indent(result.compile_output))
        failures += bool(problems)
    return 1 if failures else 0


def _requirement_problems(exercise: catalog.Exercise, solution: JudgeResult) -> list[str]:
    """Every test that ran must belong to a requirement, and every listed test must have run."""
    if not solution.tests:
        return []
    ran = {t.method for t in solution.tests}
    listed = {method for r in exercise.requirements for method in r.tests}
    problems = []
    if ran - listed:
        problems.append(f"tests not in any requirement: {', '.join(sorted(ran - listed))}")
    if listed - ran:
        problems.append(f"requirement tests that did not run: {', '.join(sorted(listed - ran))}")
    return problems


def _print_result(result: JudgeResult) -> None:
    print(f"[{result.status.value}] {result.message}  ({result.duration_ms} ms)")
    for test in result.tests:
        mark = "✔" if test.passed else "✘"
        print(f"  {mark} {test.name}" + (f"：{test.message}" if test.message else ""))
    for title, text in (
        ("编译输出", result.compile_output),
        ("程序输出", result.stdout),
        ("错误输出", result.stderr),
    ):
        if text.strip():
            print(f"--- {title} ---\n{text}")


def _indent(text: str) -> str:
    return "\n".join("    " + line for line in text.splitlines())


def _read(path: Path) -> str:
    return path.read_text(encoding="utf-8")


if __name__ == "__main__":
    sys.exit(main())
