# Java Gym

A self-hosted Java practice platform for beginners: read a short lesson, write code in the browser, and get instant feedback from a real `javac` + JUnit 5 judge.

> **License:** All rights reserved — see [LICENSE](LICENSE). The source is published for viewing and evaluation only; it is not open source.

The user interface and all exercise content are in Chinese (the platform was built for a Chinese-speaking learner); code, comments and documentation for developers are in English, except for the internal planning notes in `docs/`.

## Screenshots

> Placeholders — images go in [`docs/images/`](docs/images/).

| Chapter lesson | Exercise editor | Judge result |
|---|---|---|
| ![Lesson page](docs/images/lesson.png) | ![Exercise editor](docs/images/editor.png) | ![Judge result](docs/images/result.png) |

## Features

- **21 chapters, 63 original exercises** — from variables and operators to classes, arrays, `ArrayList`, `HashSet`, linked lists, stacks and queues. Each chapter has an illustrated lesson with runnable mini examples and quizzes.
- **In-browser editor** (Ace) with Java highlighting; compile errors and exception lines are marked directly in the editor.
- **Run vs. Verify** — *Run* compiles and executes `main`; *Verify* runs the exercise's hidden JUnit 5 tests and shows a pass/fail checklist of requirements.
- **Two-layer live checks** — instant client-side checks for brackets, strings and comments, plus a background compile-only check after the learner stops typing.
- **Three-level hints**, unlocked strictly in order.
- **Progress tracking** — status, attempts, unlocked hints, first-pass time and the last submitted code per exercise.
- **Password login** with a 30-day "remember me" cookie (only an HMAC of the token is stored).
- **In-app feedback** on lessons and exercises, with a CLI to triage and answer it.
- **Content validation CLI** — `python -m judge check --all` proves for every exercise that the reference solution passes all tests and the starter code compiles but fails.

## Architecture

```mermaid
flowchart TD
    User([Learner's browser]) --> App

    subgraph UI
        App["app/<br/>Streamlit UI"]
    end

    subgraph Core["Core modules (no Streamlit imports)"]
        Catalog["catalog/<br/>load & validate exercises and lessons"]
        Judge["judge/<br/>run_submission() · run_program()"]
        Storage["storage/<br/>ProgressStore interface"]
    end

    App --> Catalog
    App --> Judge
    App --> Storage
    Judge --> Catalog

    Catalog --> Files[("exercises/<br/>YAML + Markdown + Java")]
    Judge --> JDK["javac --release 17<br/>+ JUnit 5 console launcher<br/>(temp dir per run, 5 s timeout,<br/>process-group kill)"]
    Storage --> DB[("SQLite (dev)<br/>Postgres (deploy)")]
```

Dependencies only point downward: `app → catalog / judge / storage`, `judge → catalog`. The UI never reads exercise files, writes SQL or calls `javac` directly.

Each exercise is a folder with `task.md`, `starter/Solution.java`, `solution/Solution.java`, `SolutionTest.java` (≥ 4 tests including edge cases), `hints.md` and `meta.yaml`; the format is specified in [`exercises/README.md`](exercises/README.md).

## Tech stack

| Area | Technology |
|---|---|
| UI | Streamlit, streamlit-ace |
| Judge | JDK (`javac --release 17`), JUnit 5 (junit-platform-console-standalone) |
| Storage | SQLAlchemy 2.x Core — SQLite locally, Postgres via `DATABASE_URL` |
| Content | YAML (PyYAML), Markdown |
| Language | Python 3.12 (fully type-annotated, frozen dataclasses across module boundaries) |
| Tests / CI | pytest, GitHub Actions |

## Tests

```bash
.venv/bin/pytest -q                         # whole test suite
.venv/bin/python -m judge check --all       # validate every exercise
```

The pytest suite covers the catalog loader and its validation errors, the judge (compile errors, failing tests, timeouts, output truncation, process cleanup), storage, the CLIs, lesson format rules, and the Streamlit pages via `streamlit.testing`. The judge tests compile and run real Java, so a JDK and the JUnit jar are required. GitHub Actions runs the full suite on every push (see [`.github/workflows/tests.yml`](.github/workflows/tests.yml)).

## How it was built

I designed and led this project: I wrote the specification and roadmap, made the design decisions (recorded in [`docs/decisions.md`](docs/decisions.md)), and reviewed and accepted every stage. The code and content were developed with [Claude Code](https://claude.com/claude-code), using project-specific subagents defined in [`.claude/agents/`](.claude/agents/):

| Subagent | Role |
|---|---|
| `lesson-author` | writes a chapter lesson following the lesson format |
| `exercise-author` | writes one original exercise (task, starter, solution, tests, hints, metadata) |
| `exercise-checker` | independently verifies an exercise; read-only, returns PASS or REJECT |
| `code-reviewer` | reviews each stage's code before it is committed; read-only |

**Verification is built into the workflow rather than left to trust:**

- **Authoring and checking are separated.** An exercise only enters the collection after a *different*, read-only agent (`exercise-checker`) accepts it.
- **Machine-checked content.** `judge check` requires the reference solution to pass all tests, the starter to compile but fail, and at least 4 tests. Lesson code examples are checked by `tests/test_lessons.py`.
- **Tests must stay green.** Every change runs pytest; each stage is reviewed by `code-reviewer`, and I decide which findings to fix before the commit.
- **Written rules.** [`CLAUDE.md`](CLAUDE.md) fixes module boundaries, judging rules (Java 17 only, no `shell=True`, per-run temp dirs, timeouts) and coding conventions; [`docs/spec.md`](docs/spec.md) is the single source of truth for interfaces.

## Security note

**The judge is not sandboxed.** Submitted Java code runs as a normal process with the same permissions as the app, limited only by a timeout, output truncation and process-group cleanup. It can read and write files and open network connections. Run Java Gym **only locally or as a private, password-protected deployment for trusted users** — never expose it to the public internet as-is.

## Running locally

Requirements: Python 3.12, a JDK 17 or newer (`javac` and `java` on `PATH`), Linux or macOS.

```bash
git clone <this-repo-url> java-gym && cd java-gym

# 1. Python environment
python3.12 -m venv .venv
.venv/bin/pip install -r requirements.lock -e '.[dev]'

# 2. JUnit 5 console launcher (not committed; checksum-verified)
V=1.14.4
curl -fsS -o vendor/junit-platform-console-standalone-$V.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$V/junit-platform-console-standalone-$V.jar
echo "7c6968cbcaf4301c729f202b23b7d736c5d88be625fc7d27ad5d746146a8bc28  vendor/junit-platform-console-standalone-$V.jar" | sha256sum -c

# 3. Login password (secrets.toml is git-ignored)
cp .streamlit/secrets.toml.example .streamlit/secrets.toml
#    then edit .streamlit/secrets.toml and set app_password

# 4. Check and start
.venv/bin/pytest -q
.venv/bin/streamlit run app/main.py --server.address localhost
```

Open <http://localhost:8501>. Progress is stored in `data/` (SQLite) unless `DATABASE_URL` is set. More commands: [`docs/usage.md`](docs/usage.md).

## Repository layout

| Path | Contents |
|---|---|
| `app/` | Streamlit UI |
| `catalog/` | exercise and lesson loader |
| `judge/` | compile, run and test submissions; `python -m judge check` |
| `storage/` | progress / feedback storage; `python -m storage` CLI |
| `exercises/` | lessons (`lessons/chNN.md`) and exercise folders |
| `tests/` | pytest suite |
| `docs/` | specification, roadmap, decision log, usage (in Chinese) |
| `.claude/agents/` | Claude Code subagent definitions |

## License

Copyright © 2026 Markcehn. **All rights reserved.** No permission is granted to use, copy, modify or distribute this code or content; see [LICENSE](LICENSE).
