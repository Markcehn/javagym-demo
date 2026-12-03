"""Turn the last run / verify result into text for the store and back (spec 4.6, ResultStore)."""

import json
import logging
from dataclasses import asdict
from typing import Any

from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult

logger = logging.getLogger(__name__)

EXAMPLE_SHOWN = "shown"  # payload of a lesson example whose output was revealed


def encode_outcome(outcome: JudgeResult | RunResult, code: str) -> str:
    """JSON with the result and the code it was produced from (for the editor marks)."""
    kind = "judge" if isinstance(outcome, JudgeResult) else "run"
    return json.dumps({"kind": kind, "code": code, "result": asdict(outcome)}, ensure_ascii=False)


def decode_outcome(payload: str | None) -> tuple[JudgeResult | RunResult, str] | None:
    """The result and its code, or None if there is none or it cannot be read (e.g. old format)."""
    if payload is None:
        return None
    try:
        data: Any = json.loads(payload)
        result = dict(data["result"])
        code = data["code"]
        if not isinstance(code, str):
            raise TypeError("code is not text")
        if data["kind"] == "judge":
            result["status"] = JudgeStatus(result["status"])
            result["tests"] = tuple(TestCaseResult(**t) for t in result["tests"])
            return JudgeResult(**result), code
        if data["kind"] == "run":
            result["status"] = RunStatus(result["status"])
            return RunResult(**result), code
        raise ValueError(f"unknown kind {data['kind']!r}")
    except (ValueError, KeyError, TypeError) as exc:  # json.JSONDecodeError is a ValueError
        logger.warning("ignoring an unreadable saved result: %s", exc)
        return None
