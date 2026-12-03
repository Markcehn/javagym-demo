"""UI smoke tests with Streamlit's headless AppTest (no browser)."""

import shutil
from pathlib import Path

import pytest
from sqlalchemy import create_engine, func, select
from streamlit.testing.v1 import AppTest

import catalog
from app.auth import LOGIN_THROTTLE, LoginThrottle, password_matches, token_hash
from app.lesson import example_key
from storage import get_store
from storage.sql import login_tokens

MAIN = str(Path(__file__).resolve().parents[1] / "app" / "main.py")
PASSWORD = "test-password-long-enough"
TIMEOUT_SECONDS = 60  # run/verify call javac and java


@pytest.fixture(autouse=True)
def db_url(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> str:
    url = f"sqlite:///{tmp_path / 'progress.db'}"
    monkeypatch.setenv("DATABASE_URL", url)
    return url


@pytest.fixture(autouse=True)
def public_collection(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    """Run the UI on the collection without the private course/ folder (as a public release would)."""
    root = tmp_path / "public-exercises"
    shutil.copytree(catalog.exercises_root(), root, ignore=shutil.ignore_patterns("course"))
    monkeypatch.setenv("JAVA_GYM_EXERCISES_DIR", str(root))


@pytest.fixture(autouse=True)
def reset_login_throttle() -> None:
    # The throttle is shared by the whole process, so tests must not leak lockouts.
    LOGIN_THROTTLE.reset()


SAMPLE = "ch01-01-coin-jar"
NOT_STARTED_ICON = ":gray[:material/radio_button_unchecked:]"  # sidebar status icons
ATTEMPTED_ICON = ":orange[:material/clock_loader_40:]"


def _app(password: str = PASSWORD, exercise: str | None = SAMPLE) -> AppTest:
    """By default open the sample exercise; exercise=None starts at the first sidebar item."""
    # Always set the secret: AppTest also reads a real .streamlit/secrets.toml if one exists.
    at = AppTest.from_file(MAIN, default_timeout=TIMEOUT_SECONDS)
    at.secrets["app_password"] = password
    if exercise:
        at.query_params["ex"] = exercise
    return at


def _login(at: AppTest, password: str = PASSWORD) -> AppTest:
    at.run()
    at.text_input[0].input(password)
    at.button[0].click()
    return at.run()


def _click(at: AppTest, label: str) -> AppTest:
    next(b for b in at.button if b.label == label).click()
    return at.run()


def _markdown(at: AppTest) -> str:
    return "\n".join(m.value for m in at.markdown)


def test_password_helpers() -> None:
    assert password_matches("abc", "abc")
    assert not password_matches("abd", "abc")
    assert not password_matches("", "abc")
    assert token_hash("token", "pw1") != token_hash("token", "pw2")


def test_refuses_to_start_without_password() -> None:
    at = _app(password="").run()
    assert "没有配置登录密码" in at.error[0].value
    assert len(at.text_input) == 0


def test_wrong_password_is_rejected() -> None:
    at = _login(_app(), "wrong")
    assert at.error[0].value == "密码错误。"
    assert len(at.sidebar.button) == 0


def test_login_shows_sample_exercise_and_sidebar() -> None:
    at = _login(_app())
    assert not at.exception
    # The title appears once, as a small heading; the "# 存钱罐" line of task.md is dropped.
    assert "#### 1. 存钱罐" in _markdown(at)
    assert not any(m.value.startswith("# 存钱罐") for m in at.markdown)
    assert ":gray-badge[未开始]" in _markdown(at)
    assert any(b.label == f"{NOT_STARTED_ICON} 1. 存钱罐" for b in at.sidebar.button)
    assert [t.label for t in at.tabs] == ["任务", "要求"]
    assert not any(b.key == f"toggle-{SAMPLE}" for b in at.button)  # opened from the sidebar
    assert at.query_params["ex"] == "ch01-01-coin-jar"


def test_first_visit_opens_first_lesson() -> None:
    at = _login(_app(exercise=None))
    assert not at.exception
    assert at.main.title[0].value == "📖 变量与基本类型"
    assert at.query_params["lesson"] == "ch01"
    labels = [b.label for b in at.sidebar.button]
    assert labels.index("变量与基本类型") < labels.index(f"{NOT_STARTED_ICON} 1. 存钱罐")  # chapter, then its exercises
    assert "期中" in at.main.caption[0].value


def test_lesson_quiz_gives_feedback() -> None:
    at = _login(_app(exercise=None))
    lesson = catalog.get_lesson("ch01")
    quiz = next(p for p in lesson.parts if isinstance(p, catalog.Quiz))
    wrong = (quiz.answer + 1) % len(quiz.options)
    at.radio(key="quiz-ch01-1").set_value(wrong)
    at = at.run()
    assert "还不对" in at.error[0].value
    at.radio(key="quiz-ch01-1").set_value(quiz.answer)
    at = at.run()
    assert at.success[0].value == "答对了！"


def test_lesson_page_embeds_runnable_exercises() -> None:
    at = _login(_app(exercise=None))
    # A cover card first: title and 打开, no editor yet.
    assert "#### 1. 存钱罐" in _markdown(at)
    assert not any(b.key == f"run-{SAMPLE}" for b in at.button)
    at.button(key=f"toggle-{SAMPLE}").click()
    at = at.run()
    assert at.button(key=f"toggle-{SAMPLE}").label == "收起"
    at.button(key=f"run-{SAMPLE}").click()
    at = at.run()
    assert not at.exception
    assert "运行结束" in _markdown(at)
    assert at.main.title[0].value == "📖 变量与基本类型"  # still on the lesson page


def test_example_output_appears_only_after_run() -> None:
    at = _login(_app(exercise=None))
    example = next(p for p in catalog.get_lesson("ch01").parts if isinstance(p, catalog.Example))
    assert example.output.count("\n") >= 1  # several lines, so line breaks are tested
    assert all(c.value != example.output.rstrip("\n") for c in at.code)
    at.button(key=f"{example_key('ch01', example)}-run").click()
    at = at.run()
    # The whole output, line breaks included, in a code box (Markdown used to join the lines).
    assert any(c.value == example.output.rstrip("\n") for c in at.code)


def test_sidebar_switches_between_exercise_and_lesson() -> None:
    at = _click(_login(_app(exercise=None)), f"{NOT_STARTED_ICON} 1. 存钱罐")
    assert "#### 1. 存钱罐" in _markdown(at)
    assert "lesson" not in at.query_params
    at = _click(at, "变量与基本类型")
    assert at.main.title[0].value == "📖 变量与基本类型"
    assert "ex" not in at.query_params


def test_malformed_lesson_is_skipped_with_warning(two_exercises: None) -> None:
    (Path(catalog.exercises_root()) / "lessons" / "ch01.md").write_text(
        "text\n\n```quiz\nkind: nonsense\n```\n", encoding="utf-8"
    )
    at = _login(_app(exercise=None))
    assert "ch01" in at.warning[0].value
    assert "#### 1. 存钱罐" in _markdown(at)  # falls back to the first exercise


def test_task_panel_collapses_and_expands() -> None:
    at = _login(_app())
    toggle = f"task-toggle-{SAMPLE}"
    at.button(key=toggle).click()
    at = at.run()
    assert not at.exception
    assert not at.tabs  # 任务 / 要求 hidden, the editor column takes the width
    assert any(b.key == f"run-{SAMPLE}" for b in at.button)
    at.button(key=toggle).click()
    at = at.run()
    assert [t.label for t in at.tabs] == ["任务", "要求"]


def test_run_shows_program_output() -> None:
    at = _click(_login(_app()), "运行")
    assert not at.exception
    assert "运行结束" in _markdown(at)
    assert any(c.value == "0" for c in at.code)  # the starter's main prints totalJiao(...) = 0


def test_verify_starter_fails_and_updates_status() -> None:
    at = _click(_login(_app()), "验证")
    assert not at.exception
    text = _markdown(at)
    assert "还没通过" in text
    assert "❌　按 1 元" in text  # requirements tab
    assert "✅　空存钱罐返回 0" in text
    assert any(b.label == f"{ATTEMPTED_ICON} 1. 存钱罐" for b in at.sidebar.button)


def _hint_headings(at: AppTest) -> list[str]:
    return [m.value for m in at.markdown if m.value.startswith("**💡 提示")]


def test_hints_unlock_one_by_one_in_result_box() -> None:
    at = _click(_login(_app()), "提示 0/3")
    assert _hint_headings(at) == ["**💡 提示 1**"]
    at = _click(at, "提示 1/3")
    assert _hint_headings(at) == ["**💡 提示 2**", "**💡 提示 1**"]  # newest first
    for label in ("提示 2/3", "提示 3/3"):  # stays at 3 and can be shown again
        at = _click(at, label)
    assert len(_hint_headings(at)) == 3


def test_run_replaces_hints_with_result() -> None:
    at = _click(_click(_login(_app()), "提示 0/3"), "运行")
    assert _hint_headings(at) == []


def test_simple_editor_uses_text_area() -> None:
    at = _login(_app())
    assert len(at.text_area) == 0
    at.toggle(key="simple-editor").set_value(True)
    at = at.run()
    assert "public class Solution" in at.text_area[0].value


def test_result_box_shows_placeholder_before_any_action() -> None:
    at = _login(_app())
    assert any("结果会显示在这里" in c.value for c in at.caption)


def test_logout_deletes_token_created_by_password_login(db_url: str) -> None:
    at = _login(_app())  # no cookie at page load, as in a fresh browser tab
    engine = create_engine(db_url)
    count = select(func.count()).select_from(login_tokens)
    with engine.connect() as conn:
        assert conn.execute(count).scalar() == 1
    at = _click(at, "退出登录")
    with engine.connect() as conn:
        assert conn.execute(count).scalar() == 0
    assert len(at.text_input) == 1  # back at the login form


SECOND = "ch01-02-coin-jar-copy"


@pytest.fixture
def two_exercises(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    root = tmp_path / "exercises"
    shutil.copytree(catalog.exercises_root(), root)
    shutil.copytree(root / "ch01-01-coin-jar", root / SECOND)
    meta = root / SECOND / "meta.yaml"
    text = meta.read_text(encoding="utf-8")
    text = text.replace("id: ch01-01-coin-jar", f"id: {SECOND}").replace("order: 1", "order: 2")
    meta.write_text(text, encoding="utf-8")
    monkeypatch.setenv("JAVA_GYM_EXERCISES_DIR", str(root))


def test_draft_survives_switching_exercises(two_exercises: None, db_url: str) -> None:
    first = "ch01-01-coin-jar"
    at = _login(_app())
    # Simulate typing "edited" into the editor: the app saves it as a draft.
    get_store(db_url).save_draft("owner", first, "edited")
    at.session_state[f"editor-saved-{first}"] = "edited"

    at = _click(at, f"{NOT_STARTED_ICON} 2. 存钱罐")  # open the other exercise ...
    at = _click(at, f"{NOT_STARTED_ICON} 1. 存钱罐")  # ... and come back

    assert at.session_state[f"editor-initial-{first}"] == "edited"
    assert get_store(db_url).get_progress("owner", first).draft_code == "edited"


def test_short_password_refuses_to_start() -> None:
    at = _app(password="short-password").run()
    assert "密码太短" in at.error[0].value
    assert len(at.text_input) == 0


def test_throttle_locks_after_repeated_failures() -> None:
    throttle = LoginThrottle(max_failures=3, lockout=60)
    for _ in range(2):
        throttle.record_failure(now=0)
    assert throttle.seconds_locked(now=0) == 0
    throttle.record_failure(now=0)
    assert throttle.seconds_locked(now=10) == 50
    assert throttle.seconds_locked(now=61) == 0
    throttle.reset()
    assert throttle.seconds_locked(now=10) == 0


def test_locked_login_refuses_even_the_right_password() -> None:
    for _ in range(5):
        LOGIN_THROTTLE.record_failure()
    at = _login(_app())
    assert "次数过多" in at.error[0].value
    assert len(at.sidebar.button) == 0


def test_malformed_exercise_is_skipped_with_warning(two_exercises: None) -> None:
    (Path(catalog.exercises_root()) / SECOND / "hints.md").unlink()
    at = _login(_app())
    assert SECOND in at.warning[0].value
    assert len(at.sidebar.button) > 0  # the valid exercise is still listed


def test_database_url_prefers_env_then_secrets_then_sqlite() -> None:
    from storage import DEFAULT_DATABASE_URL, database_url

    env, secret = {"DATABASE_URL": "sqlite:///env.db"}, {"DATABASE_URL": "postgresql://x/y"}
    assert database_url(env, secret) == "sqlite:///env.db"
    # After a cloud restart the secret is not in os.environ yet on the first page load.
    assert database_url({}, secret) == "postgresql://x/y"
    assert database_url({}, {}) == DEFAULT_DATABASE_URL


TWO_LINES = """public class Solution {
    public static void main(String[] args) {
        System.out.println("first");
        System.out.println("second");
    }
}
"""


def _simple_editor_with(at: AppTest, code: str) -> AppTest:
    at.toggle(key="simple-editor").set_value(True)
    at = at.run()
    at.text_area[0].input(code)
    return at.run()


def test_run_output_keeps_line_breaks() -> None:
    at = _simple_editor_with(_login(_app()), TWO_LINES)
    at = _click(at, "运行")
    assert not at.exception
    assert any(c.value == "first\nsecond" for c in at.code)


def _send_feedback(at: AppTest, key: str, message: str) -> AppTest:
    at.text_input(key=f"{key}-message").input(message)
    next(b for b in at.button if b.label == "提交反馈" and key in str(b.form_id)).click()
    return at.run()


def test_exercise_feedback_attaches_code_and_last_result(db_url: str) -> None:
    at = _simple_editor_with(_login(_app()), TWO_LINES)
    at = _click(at, "运行")
    at.radio(key=f"feedback-{SAMPLE}-kind").set_value("bug")
    at = _send_feedback(at, f"feedback-{SAMPLE}", "输出不对")
    assert not at.exception
    assert any(s.value == "已提交，谢谢！" for s in at.success)
    [item] = get_store(db_url).list_feedback()
    assert (item.kind, item.message, item.status) == ("bug", "输出不对", "open")
    assert (item.chapter, item.exercise_id) == ("ch01", SAMPLE)
    assert item.code == TWO_LINES
    assert item.last_result is not None and "first\nsecond" in item.last_result


def test_lesson_feedback_and_my_feedback_page(db_url: str) -> None:
    at = _login(_app(exercise=None))
    at = _send_feedback(at, "feedback-ch01", "第二段看不懂")
    [item] = get_store(db_url).list_feedback()
    assert (item.kind, item.chapter, item.exercise_id, item.code) == (
        "lesson_wrong",
        "ch01",
        None,
        None,
    )
    get_store(db_url).resolve_feedback(item.id, "已改写第二段。")
    at = _click(at, "💬 我的反馈")
    assert at.query_params["view"] == "feedback"
    assert at.main.title[0].value == "💬 我的反馈"
    text = _markdown(at)
    assert "✅ 已处理" in text and "讲解「变量与基本类型」" in text and "第二段看不懂" in text
    assert at.info[0].value == "已改写第二段。"
    at = _click(at, "变量与基本类型")
    assert "view" not in at.query_params


def test_empty_feedback_is_not_saved(db_url: str) -> None:
    at = _send_feedback(_login(_app()), f"feedback-{SAMPLE}", "   ")
    assert at.warning[0].value == "请写一句说明再提交。"
    assert get_store(db_url).list_feedback() == []


def test_run_result_survives_reload() -> None:
    at = _click(_login(_app()), "运行")
    assert any(b.label == "✓ 已运行" for b in at.button)  # the button shows it has run
    reloaded = _login(_app())  # a fresh session, as after refreshing the page
    assert "运行结束" in _markdown(reloaded)
    assert any(c.value == "0" for c in reloaded.code)
    assert any(b.label == "✓ 已运行" for b in reloaded.button)


def test_verify_result_survives_reload_and_reset_clears_it() -> None:
    _click(_login(_app()), "验证")
    reloaded = _login(_app())
    assert "还没通过" in _markdown(reloaded)
    assert "❌　按 1 元" in _markdown(reloaded)  # requirements tab uses the restored result
    reloaded = _click(reloaded, "确认重置")
    assert "还没通过" not in _markdown(_login(_app()))


def test_revealed_example_survives_reload() -> None:
    example = next(p for p in catalog.get_lesson("ch01").parts if isinstance(p, catalog.Example))
    key = example_key("ch01", example)
    at = _login(_app(exercise=None))
    at.button(key=f"{key}-run").click()
    at = at.run()
    assert at.button(key=f"ran-{key}").disabled
    reloaded = _login(_app(exercise=None))
    assert any(c.value == example.output.rstrip("\n") for c in reloaded.code)
    assert reloaded.button(key=f"ran-{key}").disabled


def test_tagged_lesson_shows_colour_legend() -> None:
    at = _login(_app(exercise=None))
    assert any("标签颜色" in c.value for c in at.caption)
    assert "⭐ 重点 · " in _markdown(at)  # key points drawn as one-line notes
    assert "⭐ 记住：" not in _markdown(at)  # not as the raw source line
    assert any("🔍 小例子" in h.proto.body for h in at.get("html"))  # ```mini drawn as a static box
    assert not any(b.key and "mini" in b.key for b in at.button)  # ... without a 运行 button


def test_cookie_reported_by_browser_logs_in(db_url: str, monkeypatch: pytest.MonkeyPatch) -> None:
    # Community Cloud hides the cookie from st.context.cookies; the browser reports it instead.
    from datetime import UTC, datetime, timedelta

    import app.auth

    get_store(db_url).create_login_token(
        token_hash("remembered", PASSWORD), "owner", datetime.now(UTC) + timedelta(days=1)
    )
    monkeypatch.setattr(app.auth, "_browser_cookie_token", lambda: "remembered")
    at = _app().run()
    assert all(w.label != "密码" for w in at.text_input)  # no login form

    monkeypatch.setattr(app.auth, "_browser_cookie_token", lambda: "stale")
    at = _app().run()
    assert at.text_input[0].label == "密码"
    assert any("记住的登录已失效" in c.value for c in at.caption)


def test_sidebar_groups_chapters_by_lecture() -> None:
    at = _login(_app(exercise=None))  # opens ch01, taught in lecture 1
    expanders = {e.label: e for e in at.sidebar.expander}
    assert list(expanders) == [f"第 {l.number} 讲 · {l.title}" for l in catalog.list_lectures()]
    labels = [b.label for b in at.sidebar.button]
    assert "条件语句" in labels  # chapters of the other lecture are listed (collapsed)
    assert not any("雨量站" in l for l in labels)  # only the open chapter lists its exercises
    assert "0/3" in "".join(h.proto.body for h in at.sidebar.get("html"))
