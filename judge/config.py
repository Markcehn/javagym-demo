"""Judge limits and tool locations. Some values can be overridden by environment variables (spec 4.4)."""

from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path

PROJECT_ROOT = Path(__file__).resolve().parent.parent
VENDOR_DIR = PROJECT_ROOT / "vendor"
JUNIT_JAR_GLOB = "junit-platform-console-standalone-*.jar"


@dataclass(frozen=True)
class JudgeConfig:
    javac: str = "javac"
    java: str = "java"
    junit_jar: Path | None = None
    run_timeout: float = 5.0  # seconds, test run only
    compile_timeout: float = 20.0  # seconds, per javac call
    max_output_chars: int = 10_000  # per stream / message shown to the user
    max_read_bytes: int = 1_000_000  # per pipe, bounds memory while reading
    max_code_bytes: int = 64 * 1024
    max_report_bytes: int = 2_000_000  # JUnit XML report; normal reports are a few KB
    # Only these JVM areas are capped; threads and the JVM itself are not (see spec 4.4).
    jvm_heap: str = "256m"
    jvm_stack: str = "8m"
    jvm_direct_memory: str = "64m"
    jvm_metaspace: str = "128m"
    work_root: Path | None = None  # parent of temp dirs; None = system default


def default_junit_jar() -> Path | None:
    jars = sorted(VENDOR_DIR.glob(JUNIT_JAR_GLOB))
    return jars[-1] if jars else None


def load_config() -> JudgeConfig:
    env = os.environ
    jar = env.get("JAVA_GYM_JUNIT_JAR")
    defaults = JudgeConfig()
    return JudgeConfig(
        javac=env.get("JAVA_GYM_JAVAC", defaults.javac),
        java=env.get("JAVA_GYM_JAVA", defaults.java),
        junit_jar=Path(jar) if jar else default_junit_jar(),
        run_timeout=float(env.get("JAVA_GYM_RUN_TIMEOUT", defaults.run_timeout)),
    )
