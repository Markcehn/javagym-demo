"""Single-password login (spec 4.7), remembered for 30 days with a cookie token."""

import hashlib
import hmac
import json
import math
import secrets
import threading
import time
from datetime import UTC, datetime, timedelta

import streamlit as st

from storage import LoginTokenStore

PASSWORD_SECRET = "app_password"
AUTH_STATE_KEY = "authenticated"
CLEAR_COOKIE_KEY = "clear_login_cookie"
SESSION_TOKEN_KEY = "login_token"  # token created in this session; cookies are read only at page load
FAILED_LOGIN_DELAY_SECONDS = 1.0
MIN_PASSWORD_LENGTH = 16
MAX_FAILED_LOGINS = 5
LOCKOUT_SECONDS = 15 * 60
OWNER = "owner"  # the only user until multi-user support (spec 4.6)
COOKIE_NAME = "java_gym_login"
TOKEN_LIFETIME = timedelta(days=30)
COOKIE_READER_KEY = "login-cookie-reader"

# On Streamlit Community Cloud the proxy does not pass our cookie to st.context.cookies,
# so the browser reads it and hands it to Python (decisions D-11). v2 components run in
# the app page itself, not in an iframe, so document.cookie is the app's cookie.
_COOKIE_READER_JS = """
export default function(component) {
    const prefix = %s + "=";
    const found = document.cookie.split("; ").find((c) => c.startsWith(prefix));
    component.setStateValue("token", found ? found.slice(prefix.length) : "");
}
""" % json.dumps(COOKIE_NAME)


class LoginThrottle:
    """Failed-login counter shared by every session of this process.

    After MAX_FAILED_LOGINS consecutive failures, all logins are refused for
    LOCKOUT_SECONDS, even with the right password, so parallel sessions cannot
    keep guessing. A successful login resets the counter.
    """

    def __init__(
        self, max_failures: int = MAX_FAILED_LOGINS, lockout: float = LOCKOUT_SECONDS
    ) -> None:
        self._max_failures = max_failures
        self._lockout = lockout
        self._failures = 0
        self._locked_until = 0.0
        self._lock = threading.Lock()

    def seconds_locked(self, now: float | None = None) -> float:
        now = time.monotonic() if now is None else now
        with self._lock:
            return max(0.0, self._locked_until - now)

    def record_failure(self, now: float | None = None) -> None:
        now = time.monotonic() if now is None else now
        with self._lock:
            self._failures += 1
            if self._failures >= self._max_failures:
                self._locked_until = now + self._lockout
                self._failures = 0

    def reset(self) -> None:
        with self._lock:
            self._failures = 0
            self._locked_until = 0.0


LOGIN_THROTTLE = LoginThrottle()


def password_matches(given: str, expected: str) -> bool:
    """Compare in constant time so the answer does not leak through timing."""
    return hmac.compare_digest(given.encode("utf-8"), expected.encode("utf-8"))


def token_hash(token: str, password: str) -> str:
    """Hash keyed with the password: changing the password invalidates every remembered login."""
    return hmac.new(password.encode("utf-8"), token.encode("utf-8"), hashlib.sha256).hexdigest()


def configured_password() -> str | None:
    """Return the password from st.secrets, or None if it is missing or empty."""
    try:
        value = st.secrets.get(PASSWORD_SECRET)
    except FileNotFoundError:  # no secrets.toml at all
        return None
    if not isinstance(value, str) or not value:
        return None
    return value


def require_login(store: LoginTokenStore) -> str:
    """Return the user id, or show the login form and stop the script."""
    expected = configured_password()
    if expected is None:
        st.error("没有配置登录密码，应用拒绝启动。请在 `.streamlit/secrets.toml` 中设置 `app_password`。")
        st.stop()
    if len(expected) < MIN_PASSWORD_LENGTH:
        st.error(f"登录密码太短（至少 {MIN_PASSWORD_LENGTH} 位），应用拒绝启动。请修改 `app_password`。")
        st.stop()
    if st.session_state.pop(CLEAR_COOKIE_KEY, False):
        set_cookie(COOKIE_NAME, "", max_age=0)
    if st.session_state.get(AUTH_STATE_KEY):
        return OWNER

    # A remembered login: cookies are sent when the page is (re)loaded.
    token = _cookie_token()
    if token and store.find_login_token(token_hash(token, expected)) == OWNER:
        st.session_state[AUTH_STATE_KEY] = True
        return OWNER

    form_area = st.empty()
    with form_area.container():
        st.title("Java Gym")
        if token:
            # Tells "the cookie never arrives" apart from "the token is not in the database".
            st.caption("浏览器记住的登录已失效（数据库里找不到对应令牌），请重新输入密码。")
        with st.form("login"):
            given = st.text_input("密码", type="password")
            submitted = st.form_submit_button("登录")
    if submitted:
        locked = LOGIN_THROTTLE.seconds_locked()
        if locked > 0:
            st.error(f"密码错误次数过多，请 {math.ceil(locked / 60)} 分钟后再试。")
            st.stop()
        if password_matches(given, expected):
            LOGIN_THROTTLE.reset()
            form_area.empty()
            _remember_login(store, expected)
            st.session_state[AUTH_STATE_KEY] = True
            return OWNER
        LOGIN_THROTTLE.record_failure()
        time.sleep(FAILED_LOGIN_DELAY_SECONDS)
        st.error("密码错误。")
    st.stop()


def logout(store: LoginTokenStore) -> None:
    expected = configured_password()
    # st.context.cookies only shows cookies from the page load, so a token created after
    # a password login in this session is remembered separately.
    tokens = {st.session_state.pop(SESSION_TOKEN_KEY, None), _cookie_token()}
    for token in tokens:
        if token and expected:
            store.delete_login_token(token_hash(token, expected))
    st.session_state[AUTH_STATE_KEY] = False
    st.session_state[CLEAR_COOKIE_KEY] = True
    st.rerun()


def _cookie_token() -> str | None:
    """The login cookie, as the server sees it or else as the browser reported it."""
    for token in (st.context.cookies.get(COOKIE_NAME), _browser_cookie_token()):
        if isinstance(token, str) and token:
            return token
    return None


def _browser_cookie_token() -> str | None:
    if st.session_state.get(AUTH_STATE_KEY):  # logged in: keep the page free of the reader
        return st.session_state.get(COOKIE_READER_KEY + "-value")
    # Registered on each use: an identical re-registration is silent, and the registry
    # belongs to the runtime, which can be newer than this module (tests, restarts).
    reader = st.components.v2.component("java_gym_cookie_reader", js=_COOKIE_READER_JS)
    result = reader(key=COOKIE_READER_KEY, on_token_change=lambda: None)
    token = getattr(result, "token", None)
    st.session_state[COOKIE_READER_KEY + "-value"] = token
    return token


def _remember_login(store: LoginTokenStore, password: str) -> None:
    token = secrets.token_urlsafe(32)
    store.create_login_token(token_hash(token, password), OWNER, datetime.now(UTC) + TOKEN_LIFETIME)
    st.session_state[SESSION_TOKEN_KEY] = token
    set_cookie(COOKIE_NAME, token, max_age=int(TOKEN_LIFETIME.total_seconds()))


def set_cookie(name: str, value: str, max_age: int) -> None:
    """Write a cookie of the app page; it is read back via st.context.cookies on the next load."""
    # Streamlit cannot set cookies itself. st.iframe runs an HTML string in a
    # same-origin iframe, so the script can write the app page's cookie (decisions D-11).
    cookie = f"{name}={value}; Max-Age={max_age}; Path=/; SameSite=Strict"
    script = (
        "<script>const page = window.parent;"
        f"page.document.cookie = {json.dumps(cookie)}"
        " + (page.location.protocol === 'https:' ? '; Secure' : '');</script>"
    )
    st.iframe(script, height=1)
