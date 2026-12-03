"""Command line access to feedback, used for "处理反馈" (see CLAUDE.md).

    python -m storage feedback list [--all]
    python -m storage feedback resolve <id> (--reply TEXT | --reply-file FILE)
    python -m storage tokens list          # remembered logins (only hash prefixes)
"""

from __future__ import annotations

import argparse
import os
import sys
import tomllib
from pathlib import Path
from typing import Any

from sqlalchemy.engine import make_url

from storage import PROJECT_ROOT, FEEDBACK_OPEN, Feedback, database_url, get_store

SECRETS_FILE = PROJECT_ROOT / ".streamlit" / "secrets.toml"


def read_secrets(secrets_file: Path) -> dict[str, Any]:
    """The parsed secrets.toml, or an empty dict when there is none."""
    if not secrets_file.is_file():
        return {}
    return tomllib.loads(secrets_file.read_text(encoding="utf-8"))


def format_feedback(item: Feedback) -> str:
    where = item.exercise_id or f"{item.chapter} 讲解"
    lines = [
        f"=== #{item.id}  [{item.kind}]  {where}  "
        f"{item.created_at:%Y-%m-%d %H:%M} UTC  status={item.status}",
        f"message: {item.message}",
    ]
    if item.code:
        lines += ["--- code ---", item.code.rstrip()]
    if item.last_result:
        lines += ["--- last result ---", item.last_result.rstrip()]
    if item.reply:
        lines += ["--- reply ---", item.reply.rstrip()]
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="python -m storage")
    commands = parser.add_subparsers(dest="group", required=True)
    group = commands.add_parser("feedback").add_subparsers(dest="command", required=True)
    listing = group.add_parser("list", help="show open feedback (with --all: everything)")
    listing.add_argument("--all", action="store_true")
    resolve = group.add_parser("resolve", help="mark feedback as resolved, with a reply")
    resolve.add_argument("id", type=int)
    reply = resolve.add_mutually_exclusive_group(required=True)
    reply.add_argument("--reply")
    reply.add_argument("--reply-file", type=Path)
    tokens = commands.add_parser("tokens").add_subparsers(dest="command", required=True)
    tokens.add_parser("list", help="show remembered logins, newest first")
    args = parser.parse_args(argv)

    url = database_url(os.environ, read_secrets(SECRETS_FILE))
    print(f"database: {make_url(url).render_as_string(hide_password=True)}", file=sys.stderr)
    store = get_store(url)
    if args.group == "tokens":
        items = store.list_login_tokens()
        for item in items:
            print(
                f"{item.hash_prefix}  {item.user_id}  created {item.created_at:%Y-%m-%d %H:%M:%S} UTC"
                f"  expires {item.expires_at:%Y-%m-%d %H:%M} UTC"
            )
        print(f"{len(items)} login token(s)", file=sys.stderr)
        return 0
    if args.command == "list":
        items = store.list_feedback(status=None if args.all else FEEDBACK_OPEN)
        for item in reversed(items):  # oldest first: handle in the order they were sent
            print(format_feedback(item), end="\n\n")
        print(f"{len(items)} feedback item(s)", file=sys.stderr)
        return 0
    text = args.reply if args.reply is not None else args.reply_file.read_text(encoding="utf-8")
    if not text.strip():
        print("error: the reply is empty", file=sys.stderr)
        return 2
    try:
        store.resolve_feedback(args.id, text.strip())
    except KeyError:
        print(f"error: no feedback with id {args.id}", file=sys.stderr)
        return 1
    print(f"feedback #{args.id} resolved", file=sys.stderr)
    return 0
