"""Java Gym entry point: streamlit run app/main.py"""

import logging
import time
from dataclasses import dataclass
from html import escape

import streamlit as st
from streamlit_ace import st_ace

from app.auth import logout, require_login, set_cookie
from app.feedback import (
    LineProblem,
    compile_problems,
    problems_payload,
    requirement_outcomes,
    runtime_problems,
)
from app.lesson import COURSE_TEXT, chapter_badges, lesson_page
from app.results import show_judge_result, show_run_result
from app.saved_results import EXAMPLE_SHOWN, decode_outcome, encode_outcome
from app.store import app_store
from app.user_feedback import feedback_button, my_feedback_page
from app.style import apply_style, install_page_helper, show_markdown, without_title
from catalog import (
    CatalogError,
    Chapter,
    Exercise,
    Lecture,
    Lesson,
    get_lesson,
    list_chapters,
    list_lectures,
    scan_exercises,
)
from judge import JudgeResult, JudgeStatus, RunResult, RunStatus, run_program, run_submission
from storage import ATTEMPTED, MAX_HINTS, NOT_STARTED, SOLVED, ExerciseProgress, Store

logger = logging.getLogger(__name__)

DIFFICULTY_STARS = {1: "★", 2: "★★", 3: "★★★"}
NAV_ICONS = {  # sidebar status of an exercise
    NOT_STARTED: ":gray[:material/radio_button_unchecked:]",
    ATTEMPTED: ":orange[:material/clock_loader_40:]",
    SOLVED: ":green[:material/check_circle:]",
}
STATUS_TEXT = {NOT_STARTED: "未开始", ATTEMPTED: "进行中", SOLVED: "已通过"}
STATUS_COLOURS = {NOT_STARTED: "gray", ATTEMPTED: "orange", SOLVED: "green"}  # Markdown badges
EXERCISE_PARAM = "ex"  # ?ex=<exercise id> keeps the open exercise across page reloads
LESSON_PARAM = "lesson"  # ?lesson=<chapter id> keeps the open lesson across page reloads
VIEW_PARAM = "view"  # ?view=feedback opens the 我的反馈 page
FEEDBACK_VIEW = "feedback"
EDITOR_LINES = 22
SIMPLE_EDITOR_COOKIE = "java_gym_simple_editor"  # "1" / "0": the editor choice, per browser
SIMPLE_EDITOR_COOKIE_SECONDS = 365 * 24 * 3600
SIMPLE_EDITOR_KEY = "simple-editor"
TOUCH_USER_AGENTS = ("iPhone", "iPad", "Android")  # iPadOS Safari often claims to be a Mac
HINTS_VIEW = "hints"  # the result box shows the unlocked hints instead of the last result


def main() -> None:
    st.set_page_config(page_title="Java Gym", page_icon="☕", layout="wide")
    apply_style()
    store = app_store()
    user = require_login(store)
    try:
        chapters = list_chapters()
        lectures = list_lectures()
        scan = scan_exercises()
    except CatalogError:
        # The details may contain server paths: log them, show only a short message.
        logger.exception("cannot read the exercise collection")
        st.error("题库读取失败，请检查服务器日志。")
        return
    exercises = list(scan.exercises)
    if scan.broken:
        st.warning(f"有 {len(scan.broken)} 道题格式有误，已跳过：{'、'.join(scan.broken)}")
    lessons = _load_lessons(chapters)
    progress = store.list_progress(user)
    saved = store.list_last_results(user)  # item id -> payload, restored after a reload

    lesson, exercise = sidebar(chapters, exercises, lessons, progress, lectures)
    simple = simple_editor_choice()
    if st.query_params.get(VIEW_PARAM) == FEEDBACK_VIEW:
        places = {c.id: c.title for c in chapters} | {e.id: e.title for e in exercises}
        my_feedback_page(store, user, places)
    elif lesson is not None:
        chapter = next(c for c in chapters if c.id == lesson.chapter)
        items = [e for e in exercises if e.chapter == chapter.id]
        lesson_page(
            chapter,
            lesson,
            items,
            lambda e: exercise_page(
                store, user, e, progress.get(e.id), simple, saved.get(e.id), embedded=True
            ),
            lambda: feedback_button(store, user, key=f"feedback-{chapter.id}", chapter=chapter.id),
            lambda key: st.session_state.get(key, False) or key in saved,
            lambda key: _mark_example_shown(store, user, key),
        )
    elif exercise is not None:
        exercise_page(
            store, user, exercise, progress.get(exercise.id), simple, saved.get(exercise.id)
        )
    else:
        st.info("题库里还没有题目。")
        return
    install_page_helper()
    st.divider()
    if st.button("退出登录", type="tertiary", icon=":material/logout:"):
        logout(store)


def _mark_example_shown(store: Store, user: str, key: str) -> None:
    st.session_state[key] = True
    store.save_last_result(user, key, EXAMPLE_SHOWN)


# --- sidebar -------------------------------------------------------------


def _load_lessons(chapters: list[Chapter]) -> dict[str, Lesson]:
    """Lessons by chapter id; a malformed lesson is skipped with a warning."""
    lessons: dict[str, Lesson] = {}
    broken: list[str] = []
    for chapter in chapters:
        try:
            lesson = get_lesson(chapter.id)
        except CatalogError:
            logger.exception("skipping malformed lesson of %s", chapter.id)
            broken.append(chapter.id)
            continue
        if lesson is not None:
            lessons[chapter.id] = lesson
    if broken:
        st.warning(f"有 {len(broken)} 篇讲解格式有误，已跳过：{'、'.join(broken)}")
    return lessons


def sidebar(
    chapters: list[Chapter],
    exercises: list[Exercise],
    lessons: dict[str, Lesson],
    progress: dict[str, ExerciseProgress],
    lectures: list[Lecture],
) -> tuple[Lesson | None, Exercise | None]:
    """Lectures > chapters > exercises of the open chapter; returns the open lesson or exercise."""
    by_id = {e.id: e for e in exercises}
    lesson_id = st.query_params.get(LESSON_PARAM)
    selected = st.query_params.get(EXERCISE_PARAM)
    feedback_open = st.query_params.get(VIEW_PARAM) == FEEDBACK_VIEW
    if feedback_open:
        lesson_id = selected = None
    elif lesson_id not in lessons:
        lesson_id = None
        if selected not in by_id:
            # Start at the first item of the sidebar: the first lesson or exercise.
            selected = None
            first = _first_item(chapters, exercises, lessons)
            if first in lessons:
                lesson_id = first
                st.query_params[LESSON_PARAM] = first
            elif first:
                selected = first
                st.query_params[EXERCISE_PARAM] = first
    else:
        selected = None

    by_chapter = {c.id: [e for e in exercises if e.chapter == c.id] for c in chapters}
    current = lesson_id or (by_id[selected].chapter if selected else None)
    current_lecture = next((c.lecture for c in chapters if c.id == current), None)
    with st.sidebar:
        st.title("Java Gym")
        for number, title, group in _lecture_groups(chapters, lectures):
            with st.expander(f"第 {number} 讲 · {title}", expanded=number == current_lecture):
                for chapter in group:
                    _chapter_row(
                        chapter, by_chapter[chapter.id], lessons, progress, lesson_id, selected
                    )
        st.button(
            "💬 我的反馈",
            key="nav-feedback",
            type="primary" if feedback_open else "tertiary",
            width="stretch",
            on_click=_open_feedback,
        )
    if lesson_id:
        return lessons[lesson_id], None
    return None, by_id.get(selected) if selected else None


def _lecture_groups(
    chapters: list[Chapter], lectures: list[Lecture]
) -> list[tuple[int, str, list[Chapter]]]:
    """(number, title, chapters) per lecture that has chapters, in lecture order."""
    titles = {l.number: l.title for l in lectures}
    numbers = sorted({c.lecture for c in chapters})
    return [
        (n, titles.get(n, "未命名"), [c for c in chapters if c.lecture == n]) for n in numbers
    ]


def _chapter_row(
    chapter: Chapter,
    items: list[Exercise],
    lessons: dict[str, Lesson],
    progress: dict[str, ExerciseProgress],
    lesson_id: str | None,
    selected: str | None,
) -> None:
    """Chapter button with its progress and course on the right; the open chapter lists its exercises."""
    solved = sum(_status(progress, e.id) == SOLVED for e in items)
    inside = lesson_id == chapter.id or any(e.id == selected for e in items)
    state = "open" if lesson_id == chapter.id else "inside" if inside else "closed"
    with st.container(
        key=f"nav-chapter-{state}-{chapter.id}", horizontal=True, vertical_alignment="center", gap=None
    ):
        if chapter.id in lessons:
            st.button(
                chapter.title,
                help=chapter_badges(chapter),
                key=f"nav-lesson-{chapter.id}",
                type="tertiary",
                width="stretch",
                on_click=_open_lesson,
                args=(chapter.id,),
            )
        elif items:
            st.button(
                chapter.title,
                help=chapter_badges(chapter),
                key=f"nav-lesson-{chapter.id}",
                type="tertiary",
                width="stretch",
                on_click=_open_exercise,
                args=(items[0].id,),
            )
        else:
            st.markdown(chapter.title)
        st.html(
            f'<div class="nav-meta"><b>{solved}/{len(items)}</b>'
            f"<span>{COURSE_TEXT[chapter.course]}</span></div>"
        )
    if not inside:
        return
    with st.container(key=f"nav-exercises-{chapter.id}", gap=None):
        if not items:
            st.caption("这一章还没有题目。")
        for e in items:
            st.button(
                f"{NAV_ICONS[_status(progress, e.id)]} {e.position}. {e.title}",
                key=f"nav-{e.id}",
                type="primary" if e.id == selected else "tertiary",
                width="stretch",
                on_click=_open_exercise,
                args=(e.id,),
            )


def _first_item(
    chapters: list[Chapter], exercises: list[Exercise], lessons: dict[str, Lesson]
) -> str | None:
    """Chapter id of the first lesson or id of the first exercise, in sidebar order."""
    for chapter in chapters:
        if chapter.id in lessons:
            return chapter.id
        for e in exercises:
            if e.chapter == chapter.id:
                return e.id
    return None


def simple_editor_choice() -> bool:
    """Sidebar switch for a plain text box instead of the code editor (for touch devices)."""
    saved = st.context.cookies.get(SIMPLE_EDITOR_COOKIE)
    if SIMPLE_EDITOR_KEY not in st.session_state:
        agent = st.context.headers.get("User-Agent", "")
        touch = any(t in agent for t in TOUCH_USER_AGENTS)
        default = saved == "1" if saved in ("0", "1") else touch
        st.session_state[SIMPLE_EDITOR_KEY] = default
    with st.sidebar:
        st.divider()
        simple = st.toggle(
            "简单编辑器（iPad / 手机）",
            key=SIMPLE_EDITOR_KEY,
            help="触屏设备上代码编辑器可能无法输入，打开后改用普通文本框。这台设备会记住这个选择。",
        )
        wanted = "1" if simple else "0"
        if saved != wanted and st.session_state.get("simple-editor-cookie") != wanted:
            set_cookie(SIMPLE_EDITOR_COOKIE, wanted, SIMPLE_EDITOR_COOKIE_SECONDS)
            st.session_state["simple-editor-cookie"] = wanted
    return simple


def _open_exercise(exercise_id: str) -> None:
    st.query_params.pop(LESSON_PARAM, None)
    st.query_params.pop(VIEW_PARAM, None)
    st.query_params[EXERCISE_PARAM] = exercise_id


def _open_lesson(chapter_id: str) -> None:
    st.query_params.pop(EXERCISE_PARAM, None)
    st.query_params.pop(VIEW_PARAM, None)
    st.query_params[LESSON_PARAM] = chapter_id


def _open_feedback() -> None:
    st.query_params.pop(EXERCISE_PARAM, None)
    st.query_params.pop(LESSON_PARAM, None)
    st.query_params[VIEW_PARAM] = FEEDBACK_VIEW


def _status(progress: dict[str, ExerciseProgress], exercise_id: str) -> str:
    item = progress.get(exercise_id)
    return item.status if item else NOT_STARTED


# --- exercise page -------------------------------------------------------


def exercise_page(
    store: Store,
    user: str,
    exercise: Exercise,
    progress: ExerciseProgress | None,
    simple: bool,
    saved_result: str | None,
    embedded: bool = False,
) -> None:
    """One exercise; `embedded` = drawn below a lesson, among the chapter's other exercises.

    `saved_result` is the stored last result, shown when this session has none yet.
    """
    open_key = f"open-{exercise.id}"
    is_open = not embedded or st.session_state.get(open_key, False)
    _exercise_header(exercise, progress, open_key if embedded else None, is_open)
    if not is_open:
        return  # a cover card: the work area appears after 打开

    keys = _Keys(exercise.id)
    _restore_outcome(keys, saved_result)
    outcome: JudgeResult | RunResult | None = st.session_state.get(keys.outcome)
    hints_unlocked = progress.hints_unlocked if progress else 0

    # Always three columns, only their widths change: a different column count would
    # remount the editor, which then shows its stale initial code.
    collapsed = st.session_state.get(keys.task_collapsed, False)
    task_column, toggle_column, work_column = st.columns(
        TASK_COLLAPSED_RATIO if collapsed else TASK_WORK_RATIO, gap="small"
    )
    with toggle_column:
        st.button(
            "",
            key=f"task-toggle-{exercise.id}",
            icon=":material/chevron_right:" if collapsed else ":material/chevron_left:",
            help="展开左栏（任务 / 要求）" if collapsed else "收起左栏，让编辑器占满宽度",
            on_click=_toggle_open,
            args=(keys.task_collapsed,),
        )
    if not collapsed:
        with task_column:
            with st.container(
                height=TASK_PANEL_HEIGHT, border=True, key=f"task-panel-{exercise.id}"
            ):
                task_tab, requirements_tab = st.tabs(["任务", "要求"], key=f"tabs-{exercise.id}")
                with task_tab:
                    show_markdown(without_title(exercise.task_md))
                with requirements_tab:
                    _show_requirements(exercise, outcome)
    with work_column:
        _work_area(store, user, exercise, keys, outcome, hints_unlocked, progress, simple)


# Widths of the 任务 panel, the 收起 / 展开 button and the editor / toolbar / result column.
TASK_WORK_RATIO = (5, 0.35, 7)
TASK_COLLAPSED_RATIO = (0.01, 0.35, 12)  # columns need a positive width; the first stays empty
TASK_PANEL_HEIGHT = 780  # pixels, about the height of the right column; longer tasks scroll


def _exercise_header(
    exercise: Exercise, progress: ExerciseProgress | None, open_key: str | None, is_open: bool
) -> None:
    """Number and title (shown only here), difficulty, topics, status; 打开 / 收起 if embedded."""
    status = progress.status if progress else NOT_STARTED
    attempts = f"　·　已验证 {progress.attempts} 次" if progress and progress.attempts else ""
    with st.container(horizontal=True, vertical_alignment="center", gap="medium"):
        with st.container(gap=None):
            st.markdown(f"#### {exercise.position}. {exercise.title}")
            if exercise.source:
                st.caption(f"来源：{exercise.source}")
            st.markdown(
                f":{STATUS_COLOURS[status]}-badge[{STATUS_TEXT[status]}]　"
                f'<span class="exercise-meta">难度 {DIFFICULTY_STARS.get(exercise.difficulty, "")}'
                f"　·　知识点：{escape('、'.join(exercise.topics))}{attempts}</span>",
                unsafe_allow_html=True,
            )
        if open_key is not None:
            st.button(
                "收起" if is_open else "打开",
                key=f"toggle-{exercise.id}",
                icon=":material/expand_less:" if is_open else ":material/expand_more:",
                type="secondary" if is_open else "primary",
                on_click=_toggle_open,
                args=(open_key,),
            )


def _toggle_open(open_key: str) -> None:
    st.session_state[open_key] = not st.session_state.get(open_key, False)


def _work_area(
    store: Store,
    user: str,
    exercise: Exercise,
    keys: "_Keys",
    outcome: JudgeResult | RunResult | None,
    hints_unlocked: int,
    progress: ExerciseProgress | None,
    simple: bool,
) -> None:
    """Editor, toolbar and result box, top to bottom (the right column of an open exercise).

    The editor is drawn last into the top slot: a reset must happen before it is drawn,
    and the button actions afterwards, because they need its current code.
    """
    editor_slot = st.container()
    with st.container(horizontal=True, gap="small"):
        if isinstance(outcome, RunResult):
            # Grey "已运行" (CSS on the ran- key); clicking runs the current code again.
            run_clicked = st.button(
                "✓ 已运行", key=f"ran-{exercise.id}", help="改了代码后可以再点一次重新运行"
            )
        else:
            run_clicked = st.button("运行", key=f"run-{exercise.id}", icon=":material/play_arrow:")
        verify_clicked = st.button(
            "验证", key=f"verify-{exercise.id}", icon=":material/task_alt:", type="primary"
        )
        # on_click runs before the next script run, so the counter on the button is current.
        st.button(
            f"提示 {hints_unlocked}/{MAX_HINTS}",
            key=f"hint-{exercise.id}",
            icon=":material/lightbulb:",
            help="每点一次解锁下一条提示，显示在结果框里；全部解锁后点击可再次查看",
            on_click=_unlock_hint,
            args=(store, user, exercise.id, keys),
        )
        with st.popover("重置代码", icon=":material/restart_alt:", key=f"reset-menu-{exercise.id}"):
            st.write("把编辑器恢复成初始代码？当前代码会丢失。")
            reset_clicked = st.button("确认重置", key=f"reset-{exercise.id}")
        # The editor fragment keeps keys.code current, so this is the code on screen.
        feedback_button(
            store,
            user,
            key=f"feedback-{exercise.id}",
            chapter=exercise.chapter,
            exercise_id=exercise.id,
            code=st.session_state.get(keys.code),
            outcome=outcome,
        )

    if reset_clicked:
        _reset_editor(store, user, exercise, keys)
        outcome = None

    with st.container(height=RESULT_BOX_HEIGHT, border=True):
        result_slot = st.empty()
    with result_slot.container():
        if st.session_state.get(keys.view) == HINTS_VIEW and hints_unlocked:
            _show_hints(exercise, hints_unlocked)
        else:
            _show_outcome(exercise, outcome)

    with editor_slot:
        _editor(store, user, exercise, progress, keys, simple)
    code: str = st.session_state[keys.code]

    if run_clicked or verify_clicked:
        with result_slot.container():
            with st.spinner("正在编译并运行……"):
                outcome = _run_or_verify(store, user, exercise, code, verify_clicked)
        st.session_state[keys.outcome] = outcome
        st.session_state[keys.outcome_code] = code
        store.save_last_result(user, exercise.id, encode_outcome(outcome, code))
        st.session_state.pop(keys.view, None)  # show the new result, not the hints
        # Redraw everything: requirement list, sidebar status, result box, editor marks.
        st.rerun()


RESULT_BOX_HEIGHT = 220  # pixels; longer results and hints scroll inside the box
AUTO_CHECK_IDLE_SECONDS = 1.0  # quiet time after the last keystroke before compiling
AUTO_CHECK_POLL_SECONDS = 0.5  # how often the editor fragment looks for that quiet time


@dataclass(frozen=True)
class AutoCheck:
    code: str
    status: RunStatus
    message: str
    problems: tuple[LineProblem, ...]


class _Keys:
    """Session-state keys for one exercise."""

    def __init__(self, exercise_id: str) -> None:
        self.outcome = f"outcome-{exercise_id}"  # last JudgeResult / RunResult
        self.outcome_code = f"outcome-code-{exercise_id}"  # code it was produced from
        self.initial = f"editor-initial-{exercise_id}"  # value handed to the editor
        self.code = f"editor-code-{exercise_id}"  # latest code reported by the editor
        self.saved = f"editor-saved-{exercise_id}"  # last draft written to storage
        self.changed_at = f"editor-changed-{exercise_id}"  # time.monotonic() of last change
        self.check = f"auto-check-{exercise_id}"  # AutoCheck of the latest quiet code
        self.view = f"result-view-{exercise_id}"  # HINTS_VIEW, or absent for the last result
        self.restored = f"outcome-restored-{exercise_id}"  # saved result looked at once
        self.version = f"editor-version-{exercise_id}"  # bumped on reset -> new editor
        self.task_collapsed = f"task-collapsed-{exercise_id}"  # left 任务 panel hidden
        self.editor_prefix = f"editor-{exercise_id}"


def _restore_outcome(keys: _Keys, saved_result: str | None) -> None:
    """Once per session: bring back the stored last result (lost from session state on reload)."""
    state = st.session_state
    if keys.restored in state:
        return
    state[keys.restored] = True
    decoded = decode_outcome(saved_result)
    if decoded is not None and keys.outcome not in state:
        state[keys.outcome], state[keys.outcome_code] = decoded


def _show_requirements(exercise: Exercise, outcome: JudgeResult | RunResult | None) -> None:
    tests = outcome.tests if isinstance(outcome, JudgeResult) else ()
    for item in requirement_outcomes(exercise.requirements, tests):
        mark = {True: "✅", False: "❌", None: "⚪"}[item.passed]
        st.markdown(f"{mark}　{item.requirement.text}")
    if not isinstance(outcome, JudgeResult):
        st.caption("点击「验证」后，每条要求会显示是否满足。")


def _unlock_hint(store: Store, user: str, exercise_id: str, keys: _Keys) -> None:
    store.unlock_next_hint(user, exercise_id)  # stays at MAX_HINTS once all are unlocked
    st.session_state[keys.view] = HINTS_VIEW


def _show_hints(exercise: Exercise, unlocked: int) -> None:
    """Unlocked hints, newest first, so the one just unlocked is visible without scrolling."""
    for level in reversed(range(unlocked)):
        st.markdown(f"**💡 提示 {level + 1}**")
        st.markdown(exercise.hints[level])
    st.caption("点击「运行」或「验证」后，这里会重新显示结果。")


def _show_outcome(exercise: Exercise, outcome: JudgeResult | RunResult | None) -> None:
    if isinstance(outcome, JudgeResult):
        show_judge_result(exercise, outcome)
    elif isinstance(outcome, RunResult):
        show_run_result(outcome)
    else:
        st.caption("点击「运行」查看程序输出，点击「验证」检查答案。结果会显示在这里。")


def _run_or_verify(
    store: Store, user: str, exercise: Exercise, code: str, verify: bool
) -> JudgeResult | RunResult:
    if not verify:
        return run_program(code)
    result = run_submission(exercise.id, code)
    if result.status is not JudgeStatus.INTERNAL_ERROR:
        store.record_attempt(
            user, exercise.id, code, result.status.value, result.tests_passed, result.tests_total
        )
    return result


@st.fragment(run_every=AUTO_CHECK_POLL_SECONDS)
def _editor(
    store: Store,
    user: str,
    exercise: Exercise,
    progress: ExerciseProgress | None,
    keys: _Keys,
    simple: bool,
) -> None:
    """The editor with draft saving and the background compile check.

    As a fragment, typing and the periodic check only redraw this part of the page.
    The editor's arguments never change after it is created: any change would overwrite
    what the user is typing. Problem marks reach the editor through the page helper
    script instead (decisions D-14). The current code is left in st.session_state[keys.code].
    """
    state = st.session_state
    if keys.saved not in state:  # first time this exercise is shown in this session
        state[keys.saved] = (progress.draft_code if progress else None) or exercise.starter_code
        state[keys.changed_at] = time.monotonic()
    suffix = "-simple" if simple else ""  # a separate widget, so switching keeps the latest code
    editor_key = f"{keys.editor_prefix}-{state.get(keys.version, 0)}{suffix}"
    if editor_key not in state:
        # A new editor: first view, after a reset, or back from another exercise
        # (Streamlit forgets widgets that were not drawn). Start from the latest code.
        state[keys.initial] = state[keys.saved]

    st.markdown('<div class="file-tab">Solution.java</div>', unsafe_allow_html=True)
    if simple:
        code = _simple_editor(state[keys.initial], editor_key, exercise.id)
    else:
        code = st_ace(
            value=state[keys.initial],
            language="java",
            theme="chrome",
            keybinding="vscode",
            tab_size=4,
            font_size=15,
            min_lines=EDITOR_LINES,
            show_gutter=True,
            auto_update=True,
            key=editor_key,
        )
    now = time.monotonic()
    if code != state[keys.saved]:
        store.save_draft(user, exercise.id, code)
        state[keys.saved] = code
        state[keys.changed_at] = now
    state[keys.code] = code

    check: AutoCheck | None = state.get(keys.check)
    quiet = now - state[keys.changed_at] >= AUTO_CHECK_IDLE_SECONDS
    # The starter always compiles: skip it, so opening a chapter does not run javac per exercise.
    untouched = check is None and code == exercise.starter_code
    if quiet and not untouched and (check is None or check.code != code):
        result = run_program(code, compile_only=True)
        # Failures (timeout, internal error) are kept too, so the same code is not retried
        # every poll; the next edit triggers a new check.
        check = AutoCheck(
            code, result.status, result.message, tuple(compile_problems(result.compile_output))
        )
        state[keys.check] = check
    _publish_problems(keys, check, code)


def _simple_editor(initial: str, key: str, exercise_id: str) -> str:
    """Plain text box for touch devices, where the Ace editor may not accept input.

    The container key gives the page helper a stable selector to switch off autocorrect.
    The value reaches the server when the box loses focus (e.g. tapping 运行).
    """
    with st.container(key=f"java-gym-simple-editor-{exercise_id}"):
        return st.text_area(
            "Solution.java",
            value=initial,
            height=EDITOR_LINES * 24,
            key=key,
            label_visibility="collapsed",
        )


def _publish_problems(keys: _Keys, check: AutoCheck | None, code: str) -> None:
    """Hand the server-side problems to the page helper, plus a one-line check summary."""
    state = st.session_state
    outcome: JudgeResult | RunResult | None = state.get(keys.outcome)
    outcome_code: str | None = state.get(keys.outcome_code)
    outcome_problems = (
        compile_problems(outcome.compile_output) + runtime_problems(outcome) if outcome else []
    )
    entries: list[tuple[str, list[LineProblem]]] = []
    if check is not None:
        same_code = outcome_code == check.code
        entries.append((check.code, list(check.problems) + (outcome_problems if same_code else [])))
    if outcome_code is not None and (check is None or outcome_code != check.code):
        entries.append((outcome_code, outcome_problems))

    summary = _check_summary(check) if check is not None and check.code == code else ""
    payload = escape(problems_payload(entries), quote=True)
    st.markdown(
        f'<div class="java-gym-problems" hidden data-problems="{payload}"></div>'
        f'<div class="check-summary">{escape(summary)}</div>',
        unsafe_allow_html=True,
    )


def _check_summary(check: AutoCheck) -> str:
    if check.status is RunStatus.SUCCESS:
        return "✓ 自动检查：代码可以编译"
    errors = [p for p in check.problems if p.is_error]
    if errors:
        first = errors[0]
        more = f"（共 {len(errors)} 处）" if len(errors) > 1 else ""
        return f"✗ 自动检查：第 {first.line} 行 {first.text}{more}"
    if check.status is RunStatus.COMPILE_ERROR:  # rejected before javac, e.g. code too large
        return f"✗ 自动检查：{check.message}"
    return f"⚠ 自动检查没有完成：{check.message}"


def _reset_editor(store: Store, user: str, exercise: Exercise, keys: _Keys) -> None:
    state = st.session_state
    state[keys.version] = state.get(keys.version, 0) + 1
    state[keys.saved] = exercise.starter_code
    state[keys.changed_at] = time.monotonic()
    for key in (keys.outcome, keys.outcome_code, keys.check, keys.view):
        state.pop(key, None)
    store.save_draft(user, exercise.id, exercise.starter_code)
    store.clear_last_result(user, exercise.id)


main()
