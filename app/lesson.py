"""The chapter page: the lesson (text, examples, quizzes) on top, the chapter's exercises below."""

from collections.abc import Callable

import streamlit as st

from app.style import cheer, code_hash, show_code, show_markdown
from catalog import Chapter, Example, Exercise, Lesson, Quiz

# Shown under an example after 运行; picked by example number so it does not change on reruns.
CHEERS = (
    "👏 跑起来了！和你猜的一样吗？",
    "👍 不错！对照代码，看看每一行打印了什么。",
    "🌱 又看懂一个例子，继续往下吧。",
    "💪 猜错也没关系，弄明白为什么才是收获。",
)
# Term tags in lesson text (README section 9); the legend appears when a lesson uses them.
TAG_MARK = "-background["
TAG_LEGEND = (
    "标签颜色：:green-background[概念]　:violet-background[Java 关键字 / 语法]"
    "　:red-background[常见错误 / 注意]　:gray[灰字是补充说明]"
)
EXAMPLE_RATIO = (3, 2)  # widths of an example's code and its 运行 / output column
QUIZ_LABELS = {"choice": "🤔 小测验", "output": "🔮 猜输出"}
COURSE_TEXT = {"FoP": "FoP", "ItI": "ItI", "both": "FoP + ItI"}


def chapter_badges(chapter: Chapter) -> str:
    """Short source line, e.g. "来源：FoP + ItI　·　🎯 期中"."""
    text = f"来源：{COURSE_TEXT[chapter.course]}"
    return text + "　·　🎯 期中" if chapter.midterm else text


def example_key(chapter: str, example: Example) -> str:
    """Saved-result key of an example, e.g. "example-ch03-1a2b3c4d5e6f".

    Based on the code, not the position, so inserting an example does not shift the
    "已运行" state onto another one. Example codes are unique per chapter (tests check it).
    """
    return f"example-{chapter}-{code_hash(example.code)}"


def lesson_page(
    chapter: Chapter,
    lesson: Lesson,
    exercises: list[Exercise],
    show_exercise: Callable[[Exercise], None],
    show_feedback: Callable[[], None],
    example_shown: Callable[[str], bool],
    mark_example_shown: Callable[[str], None],
) -> None:
    """`example_shown(key)` / `mark_example_shown(key)` read and save whether an output was revealed."""
    st.title(f"📖 {chapter.title}")
    st.caption(f"{chapter_badges(chapter)}　·　{chapter.description}")
    show_feedback()
    with st.container(key="lesson-body"):  # the key lets the CSS style lesson headings
        if any(isinstance(p, str) and TAG_MARK in p for p in lesson.parts):
            st.caption(TAG_LEGEND)
        quizzes = examples = 0
        for part in lesson.parts:
            if isinstance(part, Quiz):
                quizzes += 1
                _quiz(part, f"quiz-{lesson.chapter}-{quizzes}")
            elif isinstance(part, Example):
                examples += 1
                key = example_key(lesson.chapter, part)
                _example(part, key, examples, example_shown(key), mark_example_shown)
            else:
                show_markdown(part)

    st.divider()
    st.header("✍️ 动手练习")
    if not exercises:
        st.caption("这一章的练习还在准备中。")
        return
    st.caption("做题时可以随时往上翻看讲解。")
    for e in exercises:
        with st.container(border=True):
            show_exercise(e)


def _example(
    example: Example,
    key: str,
    number: int,
    shown: bool,
    mark_shown: Callable[[str], None],
) -> None:
    """Code on the left; 运行 and an empty output box on the right (guess first, then run)."""
    code_column, output_column = st.columns(EXAMPLE_RATIO, gap="medium")
    with code_column:
        show_code(example.code)
    with output_column:
        with st.container(horizontal=True, gap="small", vertical_alignment="center"):
            if shown:
                # The ran- key turns the button grey (CSS); the output stays revealed after a reload.
                st.button("✓ 已运行", key=f"ran-{key}", disabled=True)
                cheer(CHEERS[(number - 1) % len(CHEERS)])
            else:
                if st.button("运行", key=f"{key}-run", icon=":material/play_arrow:"):
                    mark_shown(key)
                    st.rerun()
                st.caption("先想一想会打印什么，再点「运行」。")
        # st.code keeps every line break; HTML <pre> inside st.markdown joined the lines.
        with st.container(key=f"{key}-output"):
            show_code(example.output if shown else " ", "text")


def _quiz(quiz: Quiz, key: str) -> None:
    """Question on top; with code: code on the left, options and feedback on the right."""
    with st.container(border=True):
        st.markdown(f"**{QUIZ_LABELS[quiz.kind]}**　{quiz.question}")
        if not quiz.code:
            _quiz_answer(quiz, key)
            return
        code_column, answer_column = st.columns(EXAMPLE_RATIO, gap="medium")
        with code_column:
            show_code(quiz.code)
        with answer_column:
            _quiz_answer(quiz, key)


def _quiz_answer(quiz: Quiz, key: str) -> None:
    """Options, then right / wrong and the explanation once one is picked."""
    choice = st.radio(
        "选择答案",
        range(len(quiz.options)),
        format_func=lambda i: quiz.options[i],
        index=None,
        key=key,
        label_visibility="collapsed",
    )
    if choice is None:
        return
    if choice == quiz.answer:
        st.success("答对了！", icon=":material/check_circle:")
    else:
        st.error("还不对，再想想？也可以看下面的解释。", icon=":material/cancel:")
    with st.expander("解释", expanded=choice == quiz.answer):
        show_markdown(quiz.explanation)
