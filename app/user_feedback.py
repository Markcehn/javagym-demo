"""User feedback on lessons and exercises: the 反馈 button and the 我的反馈 page.

Not to be confused with app.feedback, which turns judge results into hints for the editor.
"""

from __future__ import annotations

from datetime import datetime
from zoneinfo import ZoneInfo

import streamlit as st

from judge import JudgeResult, RunResult
from storage import FEEDBACK_KINDS, FEEDBACK_RESOLVED, Feedback, Store

KIND_LABELS = {
    "lesson_wrong": "讲解有误",
    "lesson_unclear": "讲解不清楚",
    "exercise_wrong": "题目有误",
    "bug": "程序 bug",
    "suggestion": "建议",
}
assert tuple(KIND_LABELS) == FEEDBACK_KINDS
MAX_MESSAGE_CHARS = 500
MAX_CODE_CHARS = 20_000
MAX_RESULT_CHARS = 4_000
LOCAL_TIME = "Europe/Berlin"


def result_summary(outcome: JudgeResult | RunResult | None) -> str | None:
    """Plain-text record of the last run / verify result, attached to feedback."""
    if outcome is None:
        return None
    kind = "验证" if isinstance(outcome, JudgeResult) else "运行"
    lines = [f"[{kind}] {outcome.status.value}: {outcome.message}"]
    if isinstance(outcome, JudgeResult):
        lines.append(f"tests: {outcome.tests_passed}/{outcome.tests_total}")
        for test in outcome.tests:
            if not test.passed:
                lines.append(f"FAILED {test.name}: {test.message or ''}")
    for title, text in (
        ("compile output", outcome.compile_output),
        ("stdout", outcome.stdout),
        ("stderr", outcome.stderr),
    ):
        if text:
            lines += [f"--- {title} ---", text.rstrip("\n")]
    return _cut("\n".join(lines), MAX_RESULT_CHARS)


def feedback_button(
    store: Store,
    user: str,
    *,
    key: str,
    chapter: str | None,
    exercise_id: str | None = None,
    code: str | None = None,
    outcome: JudgeResult | RunResult | None = None,
) -> None:
    """A 反馈 popover; chapter, exercise, code and last result are attached automatically."""
    default = "exercise_wrong" if exercise_id else "lesson_wrong"
    with st.popover("反馈", icon=":material/flag:", key=f"{key}-menu"):
        with st.form(f"{key}-form", clear_on_submit=True, border=False):
            kind = st.radio(
                "类型",
                FEEDBACK_KINDS,
                index=FEEDBACK_KINDS.index(default),
                format_func=KIND_LABELS.__getitem__,
                horizontal=True,
                key=f"{key}-kind",
            )
            message = st.text_input(
                "一句话说明", max_chars=MAX_MESSAGE_CHARS, key=f"{key}-message"
            )
            attached = "当前代码和最近一次运行结果" if exercise_id else "章节"
            st.caption(f"会自动附上{attached}。处理状态和回复见侧栏「💬 我的反馈」。")
            sent = st.form_submit_button("提交反馈", type="primary")
        if not sent:
            return
        if not message.strip():
            st.warning("请写一句说明再提交。")
            return
        store.add_feedback(
            user,
            kind,
            message.strip(),
            chapter,
            exercise_id,
            _cut(code, MAX_CODE_CHARS) if code else None,
            result_summary(outcome),
        )
        st.success("已提交，谢谢！")


def my_feedback_page(store: Store, user: str, places: dict[str, str]) -> None:
    """All feedback of this user, newest first. `places` maps chapter / exercise ids to titles."""
    st.title("💬 我的反馈")
    items = store.list_feedback(user_id=user)
    if not items:
        st.info("还没有提交过反馈。讲解页和每道题都有「反馈」按钮。")
        return
    open_count = sum(item.status != FEEDBACK_RESOLVED for item in items)
    st.caption(f"共 {len(items)} 条，未处理 {open_count} 条。")
    for item in items:
        with st.container(border=True):
            done = item.status == FEEDBACK_RESOLVED
            state = "✅ 已处理" if done else "🕓 未处理"
            st.markdown(
                f"**{state}**　·　{KIND_LABELS.get(item.kind, item.kind)}　·　"
                f"{_place(item, places)}　·　{_local(item.created_at)}"
            )
            st.markdown(f"> {item.message}")
            if item.reply:
                st.info(item.reply, icon=":material/reply:")
            if item.code or item.last_result:
                with st.expander("提交时附带的代码和运行结果"):
                    if item.code:
                        st.code(item.code, language="java")
                    if item.last_result:
                        st.code(item.last_result, language="text")


def _place(item: Feedback, places: dict[str, str]) -> str:
    if item.exercise_id:
        return f"题目「{places.get(item.exercise_id, item.exercise_id)}」"
    chapter = item.chapter or ""
    return f"讲解「{places.get(chapter, chapter)}」"


def _local(moment: datetime) -> str:
    return moment.astimezone(ZoneInfo(LOCAL_TIME)).strftime("%Y-%m-%d %H:%M")


def _cut(text: str, limit: int) -> str:
    return text if len(text) <= limit else text[:limit] + "\n…（已截断）"
