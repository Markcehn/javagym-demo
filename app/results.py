"""Result area below the editor: a one-line verdict first, details in expanders."""

from html import escape

import streamlit as st

from app.feedback import (
    compile_problems,
    requirement_outcomes,
    runtime_problems,
    unmatched_tests,
)
from app.style import cheer, verdict
from catalog import Exercise
from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, TestCaseResult

JUDGE_VERDICTS: dict[JudgeStatus, tuple[str, str]] = {
    JudgeStatus.PASSED: ("✅ 全部通过", "pass"),
    JudgeStatus.FAILED: ("❌ 还没通过", "fail"),
    JudgeStatus.COMPILE_ERROR: ("❌ 编译错误", "fail"),
    JudgeStatus.SIGNATURE_ERROR: ("❌ 方法签名与题目要求不一致", "fail"),
    JudgeStatus.TIMEOUT: ("⏱ 运行超时", "warn"),
    JudgeStatus.INTERNAL_ERROR: ("⚠ 判题系统出错", "warn"),
}
RUN_VERDICTS: dict[RunStatus, tuple[str, str]] = {
    RunStatus.SUCCESS: ("▶ 运行结束", "info"),
    RunStatus.COMPILE_ERROR: ("❌ 编译错误", "fail"),
    RunStatus.NO_MAIN: ("⚠ 没有 main 方法", "warn"),
    RunStatus.RUNTIME_ERROR: ("❌ 程序异常结束", "fail"),
    RunStatus.TIMEOUT: ("⏱ 运行超时", "warn"),
    RunStatus.INTERNAL_ERROR: ("⚠ 运行系统出错", "warn"),
}


def show_judge_result(exercise: Exercise, result: JudgeResult) -> None:
    title, kind = JUDGE_VERDICTS[result.status]
    verdict(f"{title}：{escape(result.message)}", kind)
    if result.status is JudgeStatus.PASSED:
        cheer("🎉 太棒了，这道题完成了！可以试试下一道。")

    if result.tests:
        with st.expander("测试详情", expanded=result.status is not JudgeStatus.PASSED):
            _show_tests_by_requirement(exercise, result.tests)
    _show_compile_output(result.compile_output)
    _show_runtime_lines(result)
    _show_program_output(result.stdout, result.stderr, expanded=False)
    st.caption(f"用时 {result.duration_ms / 1000:.1f} 秒")


def show_run_result(result: RunResult) -> None:
    title, kind = RUN_VERDICTS[result.status]
    verdict(f"{title}：{escape(result.message)}", kind)
    if result.status is RunStatus.SUCCESS:
        cheer("👍 程序顺利跑完了！看看输出和你想的一样吗？")
        st.caption("「运行」只执行 main 方法，不检查答案；检查答案请点「验证」。")
    _show_compile_output(result.compile_output)
    _show_runtime_lines(result)
    if result.status in (RunStatus.SUCCESS, RunStatus.RUNTIME_ERROR, RunStatus.TIMEOUT):
        _show_program_output(result.stdout, result.stderr, expanded=True)
    st.caption(f"用时 {result.duration_ms / 1000:.1f} 秒")


def _show_tests_by_requirement(exercise: Exercise, tests: tuple[TestCaseResult, ...]) -> None:
    for outcome in requirement_outcomes(exercise.requirements, tests):
        st.markdown(f"**{_mark(outcome.passed)} {outcome.requirement.text}**")
        _show_tests(outcome.tests)
    others = unmatched_tests(exercise.requirements, tests)
    if others:
        st.markdown("**其他测试**")
        _show_tests(others)


def _show_tests(tests: tuple[TestCaseResult, ...]) -> None:
    for test in tests:
        st.markdown(f"&emsp;{_mark(test.passed)} {test.name}")
        if test.message:
            st.code(test.message, language="text")


def _show_compile_output(compile_output: str) -> None:
    if not compile_output:
        return
    with st.expander("编译错误", expanded=True):
        for problem in compile_problems(compile_output):
            label = "错误" if problem.is_error else "警告"
            st.markdown(f"- **第 {problem.line} 行**（{label}）：`{problem.text}`")
        st.code(compile_output, language="text")


def _show_runtime_lines(result: JudgeResult | RunResult) -> None:
    lines = sorted({p.line for p in runtime_problems(result)})
    if lines:
        st.markdown(f"程序在 **第 {'、'.join(map(str, lines))} 行** 抛出了异常（编辑器中已标出）。")


def _show_program_output(stdout: str, stderr: str, *, expanded: bool) -> None:
    with st.expander("程序输出（System.out）", expanded=expanded):
        st.code(stdout or "（没有输出）", language="text")
    if stderr:
        with st.expander("错误输出（System.err）", expanded=expanded):
            st.code(stderr, language="text")


def _mark(passed: bool | None) -> str:
    return {True: "✅", False: "❌", None: "⚪"}[passed]
