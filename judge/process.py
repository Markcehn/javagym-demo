"""Run an external command with a wall-clock timeout and bounded output capture."""

from __future__ import annotations

import os
import signal
import subprocess
import threading
import time
from dataclasses import dataclass
from pathlib import Path
from typing import IO

READ_CHUNK = 64 * 1024
READER_JOIN_TIMEOUT = 2.0
# Only these variables reach javac/java. Everything else (e.g. DATABASE_URL and
# app_password, which Streamlit Community Cloud exports from its secrets) is withheld.
CHILD_ENV_ALLOWLIST = ("PATH", "HOME", "LANG", "LC_ALL", "LC_CTYPE", "TZ", "TMPDIR", "JAVA_HOME")


@dataclass(frozen=True)
class ProcessOutcome:
    returncode: int | None
    stdout: str
    stderr: str
    stdout_truncated: bool
    stderr_truncated: bool
    timed_out: bool
    duration_ms: int


class _BoundedReader(threading.Thread):
    """Keeps the first `limit` bytes of a pipe and discards the rest.

    The pipe is drained to the end so the child never blocks on a full pipe.
    """

    def __init__(self, stream: IO[bytes], limit: int) -> None:
        super().__init__(daemon=True)
        self._stream = stream
        self._limit = limit
        self._chunks: list[bytes] = []
        self._size = 0
        self.truncated = False

    def run(self) -> None:
        with self._stream:
            while chunk := self._stream.read1(READ_CHUNK):  # type: ignore[attr-defined]
                remaining = self._limit - self._size
                if remaining > 0:
                    kept = chunk[:remaining]
                    self._chunks.append(kept)
                    self._size += len(kept)
                if len(chunk) > max(remaining, 0):
                    self.truncated = True

    def text(self) -> str:
        return b"".join(self._chunks).decode("utf-8", errors="replace")


def child_env() -> dict[str, str]:
    """The minimal environment for external commands: secrets must not leak to user code."""
    return {key: os.environ[key] for key in CHILD_ENV_ALLOWLIST if key in os.environ}


def run_limited(cmd: list[str], *, cwd: Path, timeout: float, max_bytes: int) -> ProcessOutcome:
    """Run `cmd`; raises OSError if the executable cannot be started."""
    started = time.monotonic()
    # A new session makes the child the leader of its own process group,
    # so the whole group (including anything it spawned) can be killed at once.
    proc = subprocess.Popen(
        cmd,
        cwd=cwd,
        stdin=subprocess.DEVNULL,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        start_new_session=True,
        env=child_env(),
    )
    assert proc.stdout is not None and proc.stderr is not None
    out = _BoundedReader(proc.stdout, max_bytes)
    err = _BoundedReader(proc.stderr, max_bytes)
    out.start()
    err.start()

    timed_out = False
    try:
        proc.wait(timeout=timeout)
    except subprocess.TimeoutExpired:
        timed_out = True
    finally:
        _kill_group(proc.pid)
        proc.wait()
        out.join(READER_JOIN_TIMEOUT)
        err.join(READER_JOIN_TIMEOUT)

    return ProcessOutcome(
        returncode=None if timed_out else proc.returncode,
        stdout=out.text(),
        stderr=err.text(),
        stdout_truncated=out.truncated,
        stderr_truncated=err.truncated,
        timed_out=timed_out,
        duration_ms=int((time.monotonic() - started) * 1000),
    )


def _kill_group(pgid: int) -> None:
    try:
        os.killpg(pgid, signal.SIGKILL)
    except (ProcessLookupError, PermissionError):
        pass  # group already gone
