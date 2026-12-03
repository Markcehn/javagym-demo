"""Page CSS and the page helper script. The app always uses Streamlit's light theme."""

import hashlib
import json
import re
import zlib
from html import escape
from pathlib import Path

import streamlit as st

# Installed in this order: page_helper.js uses javaGymSyntax from java_syntax.js.
PAGE_SCRIPTS = [Path(__file__).with_name(name) for name in ("java_syntax.js", "page_helper.js")]

CSS = """
<style>
:root {
    --gym-text: #1f2328; --gym-strong: #000000; --gym-muted: #656d76;
    --gym-code-bg: #eef5fd; --gym-code-border: #c8dcf3; --gym-rule: #d8dee4;
}
/* Body text, lists and tables in the main area; text and code sizes are matched. */
[data-testid="stMain"] [data-testid="stMarkdownContainer"] :is(p, li, td, th) {
    font-size: 1.08rem; line-height: 1.8; color: var(--gym-text);
}
[data-testid="stMain"] [data-testid="stMarkdownContainer"] p { margin-bottom: 0.9rem; }
[data-testid="stMain"] [data-testid="stMarkdownContainer"] li { margin-bottom: 0.3rem; }
[data-testid="stMain"] [data-testid="stMarkdownContainer"] strong {
    color: var(--gym-strong); font-weight: 700;
}
/* Supplementary notes: > quotes are grey, without the heavy bar. */
[data-testid="stMain"] [data-testid="stMarkdownContainer"] blockquote {
    border-left: 3px solid var(--gym-rule); padding-left: 0.9rem; margin: 0.6rem 0 1rem;
}
[data-testid="stMain"] [data-testid="stMarkdownContainer"] blockquote :is(p, li) {
    color: var(--gym-muted); font-size: 1rem;
}
/* Lesson sections: clear space above each "## n." heading so groups stand apart. */
.st-key-lesson-body [data-testid="stMarkdownContainer"] h2 {
    margin-top: 2.4rem; padding-bottom: 0.4rem; border-bottom: 1px solid var(--gym-rule);
}
.st-key-lesson-body [data-testid="stMarkdownContainer"] h3 { margin-top: 1.4rem; }
/* Inline code: dark text on light grey (Streamlit's default green would read as a concept tag). */
[data-testid="stMain"] [data-testid="stMarkdownContainer"] :not(pre) > code {
    font-size: 0.92em; color: #24292f; background: #eff1f3; padding: 0.1em 0.35em;
}
/* Term tags (:green-background[…] etc.): rounded, and code inside shows the tag colour. */
[data-testid="stMain"] [data-testid="stMarkdownContainer"] span[style*="background-color"] {
    padding: 0.08em 0.3em; border-radius: 0.35em;
}
[data-testid="stMain"] [data-testid="stMarkdownContainer"] span[style*="background-color"] code {
    background: transparent; padding: 0;
}
/* Tables: tinted header, light rules. */
[data-testid="stMain"] [data-testid="stMarkdownContainer"] table {
    border-collapse: collapse; margin: 0.6rem 0 1.2rem;
}
[data-testid="stMain"] [data-testid="stMarkdownContainer"] :is(th, td) {
    border: 1px solid var(--gym-rule); padding: 0.45rem 0.8rem;
}
[data-testid="stMain"] [data-testid="stMarkdownContainer"] th {
    background: #f1f4f8; color: var(--gym-strong); font-weight: 650;
}
.verdict {
    font-size: 1.35rem; font-weight: 600; line-height: 1.4;
    padding: 0.75rem 1rem; margin: 0.5rem 0 0.75rem;
    border-left: 6px solid; border-radius: 0.5rem;
}
.verdict-pass { background: #e8f6ee; border-color: #219653; color: #17663a; }
.verdict-fail { background: #fdecec; border-color: #d63031; color: #a61e1f; }
.verdict-warn { background: #fff4e0; border-color: #e69100; color: #8a5600; }
.verdict-info { background: #eaf1fe; border-color: #3478f6; color: #1d4fb0; }
.check-summary { color: #5f6368; font-size: 0.9rem; min-height: 1.3rem; }
/* Java code: light blue box with line numbers (show_markdown passes line_numbers). */
[data-testid="stMain"] [data-testid="stCode"] :is(pre, code) {
    font-size: 1rem !important; line-height: 1.65 !important;
}
[data-testid="stMain"] [data-testid="stCode"]:has(code.language-java) pre {
    background: var(--gym-code-bg) !important; border: 1px solid var(--gym-code-border);
    border-radius: 0.5rem;
}
[data-testid="stMain"] [data-testid="stCode"]:has(code.language-java) code { color: #1f2328 !important; }
[data-testid="stMain"] [data-testid="stCode"] .linenumber {
    color: #8094ad !important; min-width: 2.2em !important; font-style: normal !important;
}
[data-testid="stMain"] .token.keyword { color: #cf222e !important; font-weight: 600; }
[data-testid="stMain"] .token.class-name { color: #8250df !important; font-weight: 600; }
[data-testid="stMain"] .token.function { color: #6639ba !important; }
[data-testid="stMain"] :is(.token.string, .token.char) { color: #0a7d32 !important; }
[data-testid="stMain"] .token.number { color: #0550ae !important; font-weight: 600; }
[data-testid="stMain"] .token.comment { color: #b35900 !important; font-style: normal; }
[data-testid="stMain"] :is(.token.operator, .token.punctuation) { color: #24292f !important; }
/* Output and other plain text: white box with a thin dark frame, like paper. */
[data-testid="stMain"] [data-testid="stCode"]:not(:has(code.language-java)) pre {
    background: #ffffff !important; border: 1px solid #24292f !important; border-radius: 0.4rem;
}
[data-testid="stMain"] [data-testid="stCode"]:not(:has(code.language-java)) :is(pre, code) {
    color: #1f2328 !important;
}
[class*="st-key-example-"][class*="-output"] [data-testid="stCode"] pre {
    min-height: 60px; max-height: 360px; overflow: auto; border-color: #d0d7de !important;
}
/* Primary buttons (验证, 打开, the open sidebar item): light pink instead of Streamlit red. */
[data-testid="stBaseButton-primary"] {
    background: #fde4ea; color: #a3264b; border: 1px solid #f3bccb;
}
[data-testid="stBaseButton-primary"]:hover {
    background: #fbd2dd; color: #8c1d3f; border-color: #e99fb3;
}
[data-testid="stBaseButton-primary"]:is(:focus, :active) {
    background: #f9c6d4; color: #8c1d3f; border-color: #e38aa3;
}
[data-testid="stBaseButton-primary"] p { color: inherit; }
/* Sidebar like macOS System Settings: grey pane, left-aligned rounded rows, lecture > chapter > exercise. */
[data-testid="stSidebar"] { background: #f5f5f7; }
[data-testid="stSidebar"] [data-testid="stExpander"] details {
    border: none; background: transparent; margin-bottom: 0.15rem;
}
[data-testid="stSidebar"] [data-testid="stExpander"] summary {
    padding: 0.45rem 0.5rem; border-radius: 8px; background: transparent; border: none;
}
[data-testid="stSidebar"] [data-testid="stExpanderDetails"] { border: none; }
[data-testid="stSidebar"] [data-testid="stExpander"] summary p {
    font-size: 0.82rem; font-weight: 650; color: #6e6e73; letter-spacing: 0.02em;
}
[data-testid="stSidebar"] [data-testid="stExpander"] summary:hover { background: rgba(0, 0, 0, 0.04); }
[data-testid="stSidebar"] [data-testid="stExpanderDetails"] { padding: 0 0 0.3rem 0; gap: 0.1rem; }
[data-testid="stSidebar"] button:is([data-testid="stBaseButton-tertiary"], [data-testid="stBaseButton-primary"]) {
    justify-content: flex-start; text-align: left; border-radius: 8px;
    padding: 0.32rem 0.6rem; min-height: 2.1rem; border: none; color: #1d1d1f;
}
[data-testid="stSidebar"] button > div { width: 100%; justify-content: flex-start; }
[data-testid="stSidebar"] button [data-testid="stMarkdownContainer"] { width: 100%; }
[data-testid="stSidebar"] button [data-testid="stMarkdownContainer"] p { text-align: left; font-size: 0.93rem; }
[data-testid="stSidebar"] [data-testid="stBaseButton-tertiary"]:hover { background: rgba(0, 0, 0, 0.05); color: #1d1d1f; }
[data-testid="stSidebar"] [data-testid="stBaseButton-primary"] { color: #a3264b; font-weight: 600; }
[data-testid="stSidebar"] [data-testid="stExpanderDetails"] [data-testid="stVerticalBlock"] { gap: 0.15rem; }
[class*="st-key-nav-chapter-"] { border-radius: 8px; padding-right: 0.6rem; flex-wrap: nowrap; }
[class*="st-key-nav-chapter-"] > div:has(.stButton) { flex: 1 1 0; min-width: 0; }
[data-testid="stSidebar"] button :is(div, span, p) { white-space: normal; overflow: visible; text-overflow: clip; }
[class*="st-key-nav-chapter-"]:hover { background: rgba(0, 0, 0, 0.05); }
[class*="st-key-nav-chapter-"] [data-testid="stBaseButton-tertiary"]:hover { background: transparent; }
[class*="st-key-nav-chapter-open-"], [class*="st-key-nav-chapter-open-"]:hover { background: #fde4ea; }
[class*="st-key-nav-chapter-open-"] button p { color: #a3264b; font-weight: 650; }
[class*="st-key-nav-chapter-inside-"] button p { font-weight: 650; }
[class*="st-key-nav-chapter-"] > div:not(:has(.stButton)) { flex: 0 0 auto !important; width: auto !important; }
.nav-meta {
    display: flex; flex-direction: column; align-items: flex-end; line-height: 1.2;
    font-size: 0.7rem; color: #8a8f98; white-space: nowrap;
}
.nav-meta b { font-size: 0.8rem; font-weight: 600; color: #6e6e73; }
[class*="st-key-nav-exercises-"] { padding: 0.1rem 0 0.3rem 1.1rem; gap: 0.1rem; }
[class*="st-key-nav-exercises-"] button [data-testid="stMarkdownContainer"] p { font-size: 0.88rem; }
/* Key points in lessons: one compact line, not a big box. */
.key-point {
    display: inline-block; margin: 0.1rem 0 0.7rem; padding: 0.25rem 0.75rem;
    background: #fff8e1; border-left: 3px solid #e0a800; border-radius: 0.35rem;
    font-size: 0.92rem; line-height: 1.6; color: var(--gym-text);
}
.key-point code { font-size: 0.9em; background: #f6ecc8; padding: 0.05em 0.3em; border-radius: 0.25rem; }
.key-point-tag { font-weight: 700; color: #9a6b00; margin-right: 0.6rem; white-space: nowrap; }
.key-point-cheer { color: #8a8f98; margin-left: 0.7rem; white-space: nowrap; }
/* 小例子: cream box with a yellow edge and a small label, unlike the blue runnable examples. */
[class*="st-key-mini-example-"] { margin: 0.2rem 0 0.6rem; max-width: 46rem; }
.mini-label {
    display: inline-block; font-size: 0.8rem; font-weight: 650; color: #8a5a00;
    background: #fff1c7; padding: 0.1rem 0.6rem; border-radius: 0.4rem 0.4rem 0 0;
}
[data-testid="stMain"] [class*="st-key-mini-example-"] [data-testid="stCode"]:has(code.language-java) pre {
    background: #fffbf0 !important; border: 1px solid #f0dfae !important;
    border-left: 4px solid #e0a800 !important; border-radius: 0 0.5rem 0.5rem 0.5rem;
}
[data-testid="stMain"] [class*="st-key-mini-example-"] [data-testid="stCode"] :is(pre, code) {
    font-size: 0.95rem !important; line-height: 1.6 !important;
}
/* Lesson diagrams: centred, with breathing room. */
[data-testid="stGraphVizChart"] { display: flex; justify-content: center; margin: 0.4rem 0 0.2rem; }
/* Exercise cover card and the 任务 panel (smaller text than the lesson). */
.exercise-meta { color: var(--gym-muted); font-size: 0.9rem; }
[class*="st-key-task-panel-"] [data-testid="stMarkdownContainer"] :is(p, li, td, th) {
    font-size: 0.95rem; line-height: 1.65;
}
[class*="st-key-task-panel-"] [data-testid="stMarkdownContainer"] :is(h2, h3) {
    font-size: 1.05rem; margin-top: 0.8rem; padding-top: 0.2rem;
}
[class*="st-key-task-panel-"] [data-testid="stCode"] :is(pre, code) {
    font-size: 0.88rem !important;
}
/* A 运行 button that has run: grey, still clickable on exercises (run again). */
[class*="st-key-ran-"] button { background: #f1f3f5; color: #57606a; border-color: #d0d7de; }
.run-cheer { color: #1a7f37; font-size: 0.95rem; }
.file-tab {
    display: inline-block; margin-top: 0.25rem;
    padding: 0.3rem 0.9rem; font-family: monospace; font-size: 0.9rem;
    border: 1px solid #d0d4dc; border-bottom: none; border-radius: 0.4rem 0.4rem 0 0;
    background: #f5f6f8;
}
</style>
"""
# Lesson diagrams (```dot): one shared look, so lessons only describe structure and roles.
DIAGRAM_DEFAULTS = (
    'graph [bgcolor="transparent", pad="0.3", nodesep="0.5", ranksep="0.7", fontname="sans-serif"];\n'
    'node [shape=box, style="rounded,filled", fontname="sans-serif", fontsize=14, fontcolor="#1f2328",'
    ' fillcolor="#eef5fd", color="#7aa7dc", penwidth=1.5, margin="0.25,0.12"];\n'
    'edge [fontname="sans-serif", fontsize=12, fontcolor="#57606a", color="#8c959f",'
    ' penwidth=1.4, arrowsize=0.8];\n'
)
# class="<role>" on a node or edge adds these attributes (README section 9 lists the roles).
DIAGRAM_ROLES = {
    "box": 'shape=Mrecord, fillcolor="#eef8ee", color="#5a9a5a"',  # a variable: {name|value}
    "result": 'fillcolor="#ffffff", color="#57606a"',  # output, final state
    "error": 'fillcolor="#fdecec", color="#d1453b"',  # error, overflow, trap
    "error-path": 'style=dashed, color="#d1453b", fontcolor="#d1453b"',  # edge taken on error
    "focus": 'fillcolor="#fff5d6", color="#d4a017"',  # the one thing to look at
}
DIAGRAM_ROLE = re.compile(r'\bclass="(?P<role>[\w-]+)"')
NODE_LABEL = re.compile(r'\blabel="(?P<text>(?:[^"\\]|\\.)*\\n(?:[^"\\]|\\.)*)"')
# Key points in lessons (README section 9): a line "⭐ 会写：…" -> a one-line note with a cheer.
KEY_POINT = re.compile(r"^⭐ (?P<kind>记住|背下来|会写)：(?P<text>.+)$", re.MULTILINE)
KEY_POINT_CHEERS = {
    "记住": ("理解了就不难记，加油！", "记牢它，后面一直会用到 💪"),
    "背下来": ("多念几遍就背下来了，加油！", "背熟它，考试直接拿分 💪"),
    "会写": ("合上讲解自己写一遍，你可以的！", "动手写一次，比看十遍都管用 💪"),
}
INLINE_CODE = re.compile(r"`([^`]+)`")
BOLD = re.compile(r"\*\*(.+?)\*\*")
# A fenced block at the start of a line: ```lang … ```. Indented fences (in lists) stay Markdown.
MINI_LANGUAGE = "mini"  # ```mini blocks: static 小例子 (README section 9)
FENCE = re.compile(r"^```(?P<lang>\w*)[ \t]*\n(?P<body>.*?)^```[ \t]*$", re.MULTILINE | re.DOTALL)


def markdown_pieces(text: str) -> list[tuple[str, str]]:
    """Split Markdown into ("markdown", text) and (language, code) pieces, in order."""
    pieces: list[tuple[str, str]] = []
    position = 0
    for match in FENCE.finditer(text):
        before = text[position : match.start()].strip()
        if before:
            pieces.append(("markdown", before))
        pieces.append((match["lang"] or "text", match["body"].rstrip("\n")))
        position = match.end()
    rest = text[position:].strip()
    if rest:
        pieces.append(("markdown", rest))
    return pieces


def show_markdown(text: str) -> None:
    """Markdown with code blocks drawn by st.code (Java with line numbers) and ```dot diagrams."""
    for kind, body in markdown_pieces(text):
        if kind == "markdown":
            _markdown_with_key_points(body)
        elif kind == "dot":
            st.graphviz_chart(styled_dot(body))
        elif kind == MINI_LANGUAGE:
            show_mini_example(body)
        else:
            show_code(body, kind)


def _markdown_with_key_points(text: str) -> None:
    position = 0
    for match in KEY_POINT.finditer(text):
        before = text[position : match.start()].strip()
        if before:
            st.markdown(before)
        st.markdown(key_point_html(match["kind"], match["text"]), unsafe_allow_html=True)
        position = match.end()
    rest = text[position:].strip()
    if rest:
        st.markdown(rest)


def key_point_html(kind: str, text: str) -> str:
    """One compact line: tag, the point (`code` and **bold** allowed), a short cheer."""
    body = BOLD.sub(r"<b>\1</b>", INLINE_CODE.sub(r"<code>\1</code>", escape(text, quote=False)))
    cheers = KEY_POINT_CHEERS[kind]
    cheer_text = cheers[zlib.crc32(text.encode("utf-8")) % len(cheers)]  # stable across reruns
    return (
        f'<div class="key-point"><span class="key-point-tag">⭐ 重点 · {kind}</span>'
        f'{body}<span class="key-point-cheer">{cheer_text}</span></div>'
    )


def without_title(task_md: str) -> str:
    """task.md without its leading "# title" line: the page header already shows the title."""
    first, _, rest = task_md.lstrip().partition("\n")
    return rest.lstrip() if first.startswith("# ") else task_md


def styled_dot(source: str) -> str:
    """Apply the shared diagram look: defaults, class roles, two-line node labels.

    A node label "Name\\nexplanation" becomes a bold name over a smaller grey line.
    Statements are expected one per line; lines with "->" are edges and keep plain labels.
    """
    lines = []
    for line in source.splitlines():
        line = DIAGRAM_ROLE.sub(lambda m: f"{m[0]}, {DIAGRAM_ROLES.get(m['role'], '')}", line)
        if "->" not in line:
            line = NODE_LABEL.sub(_two_line_label, line)
        lines.append(line)
    styled = "\n".join(lines)
    brace = styled.find("{")
    if brace < 0:
        return styled
    return f"{styled[: brace + 1]}\n{DIAGRAM_DEFAULTS}{styled[brace + 1 :]}"


def _two_line_label(match: re.Match[str]) -> str:
    def html(text: str) -> str:
        return escape(text.replace('\\"', '"'), quote=False)

    first, *rest = match["text"].split("\\n")
    below = "<br/>".join(html(line) for line in rest)
    return (
        f'label=<<b>{html(first)}</b><br/>'
        f'<font point-size="12" color="#57606a">{below}</font>>'
    )


def code_hash(code: str) -> str:
    """Short fingerprint of a piece of code, for widget and storage keys that survive lesson edits."""
    return hashlib.sha1(code.encode("utf-8")).hexdigest()[:12]


def show_mini_example(code: str) -> None:
    """A static 小例子: a few statements with the values in comments; no 运行 button."""
    with st.container(key=f"mini-example-{code_hash(code)}", gap=None):
        st.html('<span class="mini-label">🔍 小例子</span>')
        st.code(code, language="java")


def show_code(code: str, language: str = "java") -> None:
    st.code(code, language=language, line_numbers=language == "java")


def apply_style() -> None:
    st.markdown(CSS, unsafe_allow_html=True)


def install_page_helper() -> None:
    """Install the page scripts once (scroll keeping, editor problem marks).

    st.iframe runs this in a same-origin iframe; the script then adds the helper to the
    page itself, so it keeps running when Streamlit redraws or removes the iframe.
    """
    code = json.dumps("\n".join(path.read_text(encoding="utf-8") for path in PAGE_SCRIPTS))
    loader = (
        "<script>const page = window.parent;"
        "if (!page.javaGymHelper) {"
        " const script = page.document.createElement('script');"
        f" script.textContent = {code};"
        " page.document.head.appendChild(script); }</script>"
    )
    st.iframe(loader, height=1)


def verdict(text: str, kind: str) -> None:
    """One large coloured line; kind is "pass", "fail", "warn" or "info". `text` must be escaped."""
    st.markdown(f'<div class="verdict verdict-{kind}">{text}</div>', unsafe_allow_html=True)


def cheer(text: str) -> None:
    """A short green word of encouragement. `text` must not contain user input."""
    st.markdown(f'<span class="run-cheer">{text}</span>', unsafe_allow_html=True)
