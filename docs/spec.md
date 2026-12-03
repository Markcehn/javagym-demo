# Java Gym 产品规格（MVP）

> 工作名称：**Java Gym**（暂定，商业化前可改名）。
> 一个原创的 Java 编程练习平台：按章节做题，在线写代码，自动判题，逐级提示。
> 题目、文案、界面全部原创，不复制任何现有平台的内容。
> 重要的设计决定及理由见 [`decisions.md`](decisions.md)。

## 1. 目标与用户

- **MVP 用户**：项目作者本人（Java 初学者），先在共享 Linux 服务器上运行，第 3 阶段部署为只有本人使用的云端版。
- **近期目标**（D-6）：帮作者通过本学期两门大学 Java 入门课，题目贴合课程进度和上机考试。
- **长期目标**（考试后）：部署到公网并商业化，多用户、可付费。
- 因此 MVP 功能可以简单，但**分层必须清晰**：判题、存储、题库、界面互相独立，可以单独替换。

## 2. MVP 功能

| 编号 | 功能 | 说明 |
|---|---|---|
| F1 | 章节浏览 | 首页按章节列出题目，显示难度、知识点、完成状态（未开始 / 进行中 / 已通过）；章节页里每道题默认是收起的封面卡片（题号标题、难度、知识点、状态、「打开」按钮），点「打开」才展开做题区，可再「收起」；从侧边栏单独打开的题直接展开 |
| F2 | 题目页 | 只针对电脑屏幕。顶部一行：题号. 标题（小标题，只显示一次；task.md 开头的 `# 标题` 显示时自动去掉）+ 状态标签、难度、知识点。下面左右两栏：左栏「任务」面板（「任务 / 要求」两个标签页，字号较小，固定高度、栏内滚动）；两栏之间有一个按钮，一键收起/展开左栏（收起时右栏占满宽度，D-24）；右栏从上到下：编辑器（标签 Solution.java、行号、Java 高亮、浅色主题，内容为草稿或 `starter/Solution.java`）→ 工具栏「运行 / 验证 / 提示 / 重置代码 / 反馈」→ 固定高度的结果框（显示运行/验证结果；点「提示」后改为显示已解锁的提示，最新在上；内容多时框内滚动）。侧边栏「简单编辑器」开关：触屏设备改用普通文本框（D-17） |
| F3 | 运行与验证 | 「运行」只编译并执行 `main`、显示输出；「验证」= 判题；结果框第一行是大字带颜色的结论，下面是可展开的细节；「要求」清单每条显示 ✅/❌；编译错误和异常所在行在编辑器中标出：每行一条覆盖整行的红色波浪线，行号旁标记只显示该行第一个错误 |
| F3a | 自动检查 | 两层（D-14）：浏览器即时检查括号、字符串、注释（停顿约 0.4 秒）；停止输入约 1 秒后服务器只编译不判题，标出其余编译错误，编辑器下方一行显示检查结论 |
| F4 | 三级提示 | 每题 3 条提示，必须按 1→2→3 顺序逐级解锁；已解锁的提示刷新后仍可见 |
| F5 | 进度记录 | 每题记录：状态、尝试次数、已解锁提示级别、首次通过时间、最后一次提交的代码 |
| F6 | 登录 | 单一密码（存在 `st.secrets`），通过后进入应用；未登录不能访问任何页面；登录状态用 cookie 令牌记住 30 天 |
| F7 | 课程题库 | 按两门课的进度和考点边学边加的原创题，每批不超过 5 道（D-6） |

## 3. 架构

```
            ┌──────────────────────────────┐
            │  app/   Streamlit 界面（中文）  │
            └──────┬───────────┬───────────┬┘
                   │           │           │   只调用公开接口
        ┌──────────▼──┐ ┌──────▼─────┐ ┌───▼──────────┐
        │  catalog/   │ │  judge/    │ │  storage/    │
        │ 读取题库     │ │ 编译+测试   │ │ 进度存储接口  │
        └──────┬──────┘ └──────┬─────┘ └───┬──────────┘
               │               │           │
        exercises/ (文件)   javac + java   SQLite（开发）/ Postgres（部署）
                           + JUnit jar
```

### 3.1 依赖方向（硬性规则）

- `app` → `catalog`、`judge`、`storage`（只用它们 `__init__.py` 导出的公开接口）
- `judge` → `catalog`（读取测试文件路径）；**不得 import streamlit**
- `storage` → 不依赖其他业务模块；**不得 import streamlit**
- `catalog` → 不依赖其他业务模块
- 任何模块都不得反向依赖 `app`

> 说明：原始需求只列了 judge / storage / app。界面需要读取题目描述、提示和章节，判题需要找到测试文件，
> 为了不让 app 和 judge 各自直接去读文件，增加一个很薄的 `catalog/` 模块统一负责"读题库"。

### 3.2 目录结构

```
java-gym/
├── CLAUDE.md
├── pyproject.toml          # 项目元数据 + 依赖；`pip install -e .` 让各模块可以互相 import
├── .venv/                  # 虚拟环境（不进 git）
├── .streamlit/
│   ├── config.toml
│   └── secrets.toml        # 密码等（不进 git），提供 secrets.toml.example
├── vendor/                 # 第三方 jar（不进 git，按 docs 说明下载）
│   └── junit-platform-console-standalone-<ver>.jar
├── data/                   # SQLite 数据库文件（不进 git）
├── docs/  spec.md  roadmap.md  decisions.md
├── exercises/
│   ├── README.md           # 题目格式规范
│   ├── chapters.yaml       # 章节列表（顺序、标题、讲次）
│   ├── lectures.yaml       # 讲次标题（侧栏分组）
│   └── ch01-01-xxx/        # 每题一个文件夹
├── catalog/                # 题库读取
├── judge/                  # 判题引擎
├── storage/                # 进度存储
├── app/                    # Streamlit 界面，入口 app/main.py
└── tests/                  # pytest
```

## 4. 模块接口

### 4.1 catalog

```python
@dataclass(frozen=True)
class Chapter:
    id: str            # "ch01"
    title: str         # "Java 基础"
    order: int
    description: str   # 章节简介，来自 chapters.yaml
    course: str        # "FoP" / "ItI" / "both"：哪门课讲
    midterm: bool      # 是否在 FoP 期中（监督练习 1）范围内
    lecture: int       # 最早讲到它的讲次（ItI Ln / FoP Wn 的 n），侧栏按它分组

@dataclass(frozen=True)
class Lecture:
    number: int        # 1 = ItI L01 / FoP W1
    title: str         # 「入门」，来自 lectures.yaml

@dataclass(frozen=True)
class Requirement:
    text: str                 # 「要求」标签页中的一条，中文
    tests: tuple[str, ...]    # 对应的测试方法名

@dataclass(frozen=True)
class Exercise:
    id: str            # "ch01-03-even-or-odd"，等于文件夹名
    title: str
    chapter: str
    order: int
    difficulty: int    # 1..3
    topics: tuple[str, ...]
    version: int       # meta.yaml 中的版本号
    task_md: str       # task.md 内容
    starter_code: str  # starter/Solution.java 内容
    hints: tuple[str, ...]  # 恰好 3 条
    requirements: tuple[Requirement, ...]  # 3~5 条，来自 meta.yaml
    path: Path         # 题目文件夹
    source: str | None = None  # 课程题的来源标注（exercises/course/，D-25）；原创题为 None
    private: bool = False      # 课程题为 True，公开版整体排除
    position: int = 0          # 界面显示的章内顺序号（scan_exercises 里按可见题编号；其他函数等于 order）

@dataclass(frozen=True)
class HiddenExercise:           # exercises/course/hidden.yaml 的一项
    id: str
    reason: str                 # "superseded" 已被课程题替代 / "out-of-scope" 超出课程范围
    by: tuple[str, ...]         # 替代它的课程题
    note: str

def list_chapters() -> list[Chapter]
def list_lectures() -> list[Lecture]   # 按 number 排序
def list_exercises(chapter_id: str | None = None) -> list[Exercise]   # 严格：任何一道题格式错误就抛 CatalogError（judge check 用）
def scan_exercises() -> CatalogScan   # 宽松：跳过格式错误的题，CatalogScan(exercises, broken=文件夹名, hidden=隐藏的题 id)（界面用）
def list_hidden() -> dict[str, HiddenExercise]   # 没有 hidden.yaml 时为空
# 排序：章节 order → exercises/course/order.yaml 中本章列表的顺序（若有）→ 其余按 order
def get_exercise(exercise_id: str) -> Exercise   # 先找 exercises/<id>，再找 exercises/course/<id>；隐藏的题也能取到；不存在时抛 ExerciseNotFound

@dataclass(frozen=True)
class Quiz:
    kind: str                 # "choice" 选择题 / "output" 猜输出
    question: str
    code: str                 # 可为空（choice）
    options: tuple[str, ...]  # 2~4 个
    answer: int               # 正确选项下标，从 0 开始（文件里从 1 开始）
    explanation: str

@dataclass(frozen=True)
class Example:                # 讲解中的示例程序：页面先只显示代码，点「运行」才显示 output
    code: str
    output: str               # 讲解文件里写的运行结果（测试核对与实际一致）

@dataclass(frozen=True)
class Lesson:
    chapter: str
    parts: tuple[str | Example | Quiz, ...]   # str 为 Markdown 正文

def get_lesson(chapter_id: str) -> Lesson | None   # exercises/lessons/chNN.md，后接 exercises/course/lessons/chNN.md（若有）；没有讲解返回 None，格式错误抛 CatalogError
def list_lessons() -> list[Lesson]                 # 严格，按章节顺序（测试用）
```

讲解格式见 `exercises/README.md` 第 9 节。界面中格式错误的讲解跳过并提示。

`solution/Solution.java` 和 `SolutionTest.java` 不通过 `Exercise` 暴露给界面（避免答案泄露到前端）。

### 4.2 judge（两个对外入口）

```python
def run_submission(exercise_id: str, code: str, *, config: JudgeConfig | None = None) -> JudgeResult
def run_program(code: str, *, compile_only: bool = False, config: JudgeConfig | None = None) -> RunResult
# 「运行」：只执行 main，不判题；compile_only=True 时编译后即返回（SUCCESS 表示可以编译），供自动检查使用
# config 只给测试和命令行用；界面调用时不传，使用 judge/config.py 的默认值和环境变量

class JudgeStatus(str, Enum):
    PASSED         = "passed"          # 全部测试通过
    FAILED         = "failed"          # 编译成功，但有测试失败
    COMPILE_ERROR  = "compile_error"   # 用户代码编译失败
    SIGNATURE_ERROR= "signature_error" # 用户代码能编译，但测试编译失败（方法名/参数/返回类型不符）
    TIMEOUT        = "timeout"         # 运行超过时间限制
    INTERNAL_ERROR = "internal_error"  # 判题系统自身出错（找不到 jar、题目不存在等）

@dataclass(frozen=True)
class TestCaseResult:
    name: str            # 测试显示名（建议用 @DisplayName 写中文）
    passed: bool
    message: str | None  # 失败原因（已截断）；异常时为「类型: 说明（Solution.java 第 N 行）」
    method: str          # 测试方法名（不含参数），用于按「要求」分组

@dataclass(frozen=True)
class JudgeResult:
    status: JudgeStatus
    message: str         # 给用户看的一句中文总结，如「通过 3 / 5 个测试」
    tests_passed: int
    tests_total: int
    tests: tuple[TestCaseResult, ...]
    compile_output: str  # javac 输出（已截断，路径已脱敏）
    stdout: str          # 用户代码打印的内容（已去掉 JUnit 汇总，已截断）
    stderr: str          # （已截断）
    duration_ms: int
```

```python
class RunStatus(str, Enum):
    SUCCESS, COMPILE_ERROR, NO_MAIN, RUNTIME_ERROR, TIMEOUT, INTERNAL_ERROR

@dataclass(frozen=True)
class RunResult:
    status: RunStatus
    message: str
    compile_output: str
    stdout: str
    stderr: str
    duration_ms: int
```

`run_program` 与判题使用相同的临时目录、编译参数、JVM 内存限制、5 秒运行超时和输出截断，只是第 4~6 步改为
`java ... -cp out Solution`；标准输入为空，读输入的程序会抛异常结束。不会抛出异常（与 `run_submission` 相同）。

`judge` 不知道"用户"是谁，也不写数据库；记录进度是调用方（app）的事。

### 4.3 判题流程

以下路径都指临时目录下的子目录，代码中一律使用绝对路径。

1. 用 `tempfile.mkdtemp()` 建临时目录，含子目录 `src/`（用户代码）、`tests/`（测试）、`out/`（编译结果）、`run/`（测试运行时的工作目录）；`reports/`（JUnit 报告）由 JUnit 运行时自己创建。
2. 把用户代码写入 `src/Solution.java`（用户类名固定为 `Solution`，与题库中的 `starter/Solution.java`、`solution/Solution.java` 一致）。
3. **只编译用户代码**：在 `src/` 中运行 `javac --release 17 -encoding UTF-8 -d out -sourcepath src Solution.java`
   失败 → `COMPILE_ERROR`。这时测试文件还不在临时目录里，`-sourcepath` 也只允许 javac 查找 `src/`，
   所以编译错误只和用户自己的代码有关，测试源码不会出现在输出中。
4. 把 `SolutionTest.java` 复制到 `tests/`，在 `tests/` 中编译：`javac --release 17 -encoding UTF-8 -d out -cp out:<junit.jar> SolutionTest.java`
   失败 → `SIGNATURE_ERROR`（提示："你的方法名、参数或返回类型和题目要求不一致"）。
5. 在 `run/` 中运行：`java -Xmx256m -Xss8m -XX:MaxDirectMemorySize=64m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar <junit.jar> execute --class-path out --select-class SolutionTest --disable-banner --disable-ansi-colors --details=none --reports-dir=reports`
6. 解析 `reports/` 下的 JUnit XML 报告得到每个测试的结果（不解析控制台文字，更稳定）。解析前先检查报告大小。
7. 无论成功失败，`finally` 中删除临时目录。
8. 任何未预料的异常都在最外层捕获，返回 `INTERNAL_ERROR`（详情写日志，不显示给用户）；`run_submission` 不会抛出异常。

特殊情况：

| 情况 | 结果 |
|---|---|
| 代码超过 64 KB | `COMPILE_ERROR`，不调用 javac |
| 代码含有无法编码为 UTF-8 的字符（如孤立代理字符 `\ud800`） | `COMPILE_ERROR`，不调用 javac |
| 编译超过 20 秒 | `TIMEOUT`（提示稍后重试） |
| 测试进程结束但没有生成报告（如调用 `System.exit`） | `FAILED`，`tests_total = 0` |
| 没有报告，且 JVM 本身启动失败（退出码 1、stdout 为空、stderr 含 JVM 启动错误） | `INTERNAL_ERROR` |
| 报告超过 2 MB 或不是合法 XML（如异常消息过长导致 JUnit 写报告失败） | `FAILED`，`tests_total = 0` |
| 报告里没有任何测试 | `INTERNAL_ERROR` |
| 题目不存在、ID 非法、题库文件不是 UTF-8、找不到 jar、javac/java 无法启动 | `INTERNAL_ERROR` |
| 其他任何未预料的异常 | `INTERNAL_ERROR` |

用户打印的内容：JUnit 在全部测试结束后才输出汇总，判题从输出末尾找到汇总并去掉，剩下的就是用户自己打印的内容。
不使用 JUnit 的输出捕获功能（它会让报告文件随打印量无限增大）。

### 4.4 判题限制

| 项目 | 值 | 说明 |
|---|---|---|
| 运行超时 | **5 秒**（墙钟时间） | 第 5 步。超时后杀掉整个进程组（`start_new_session=True` + `os.killpg`） |
| 编译超时 | 20 秒 | 第 3、4 步各自计时；共享服务器上 javac 冷启动较慢，不计入 5 秒 |
| 输出上限 | 每路 10 000 字符 | stdout / stderr / 编译输出 / 单条失败信息，超出部分截断并标注"（输出过长，已截断）" |
| 读取上限 | 每路 1 MB | 从管道读取时就限制，防止死循环打印撑爆内存 |
| 内存 | 堆 256 MB，直接内存 64 MB，元空间 128 MB | 只限制这几块；线程栈、JVM 自身等不受限制，实测一个进程总共可占用约 500 MB（见 4.5 已知限制） |
| 报告大小 | 2 MB | 解析 XML 前检查，超过视为报告不可用 |
| 代码长度 | 64 KB | 超过直接拒绝 |

所有限制集中在 `judge/config.py`，可用环境变量覆盖：`JAVA_GYM_JAVAC`、`JAVA_GYM_JAVA`、`JAVA_GYM_JUNIT_JAR`、`JAVA_GYM_RUN_TIMEOUT`。

### 4.5 安全说明（重要）

MVP 阶段**用户代码以当前 Linux 账号身份运行，没有沙箱**，它可以读写你 home 目录里的文件。
这在"只有自己用"时可以接受；**部署到公网、开放给其他人之前，必须加沙箱**（容器 / gVisor / 独立判题服务），
见 roadmap「考试后」一节。单一密码登录只是第一道门，不能代替沙箱。

#### MVP 判题的已知限制（第 1 阶段代码审查确认，留到考试后的沙箱解决）

| 限制 | 现象 | 沙箱方案 |
|---|---|---|
| 脱离进程组的子进程杀不掉 | 用户代码用 `setsid` 等方式启动的子进程不在判题的进程组里，超时后仍存活；它继承了输出管道，判题会多等约 4 秒，并留下 2 个读线程 | 用 cgroup 或容器统一管理判题启动的所有进程，结束时整体销毁 |
| 总内存没有硬上限 | 只限制了堆、直接内存和元空间，一次提交的总内存占用可能超过 256 MB | 容器或 cgroup 内存上限 |
| 磁盘写入没有限制 | 用户代码可以在临时目录（或任何有权限的地方）写任意大的文件 | 只读文件系统 + 大小受限的临时目录；或 `RLIMIT_FSIZE` |
| 报告可以伪造 | 报告目录在用户代码可写的位置，用户代码可以自己写一份"全部通过"的报告再立即退出 | 报告目录放在用户代码无法写入的地方，并核对报告中的测试名与预期一致 |

### 4.6 storage

```python
@dataclass(frozen=True)
class ExerciseProgress:
    exercise_id: str
    status: str               # "not_started" | "attempted" | "solved"
    attempts: int
    hints_unlocked: int       # 0..3
    first_solved_at: datetime | None
    last_code: str | None     # 最后一次「验证」的代码
    draft_code: str | None    # 编辑器内容，输入时自动保存

class ProgressStore(Protocol):
    def get_progress(self, user_id: str, exercise_id: str) -> ExerciseProgress
    def list_progress(self, user_id: str) -> dict[str, ExerciseProgress]
    def record_attempt(self, user_id: str, exercise_id: str, code: str,
                       status: str, tests_passed: int, tests_total: int) -> ExerciseProgress
    def unlock_next_hint(self, user_id: str, exercise_id: str) -> int   # 返回新的级别，最多 3
    def save_draft(self, user_id: str, exercise_id: str, code: str) -> None

class LoginTokenStore(Protocol):     # 记住登录；只存令牌的哈希
    def create_login_token(self, token_hash: str, user_id: str, expires_at: datetime) -> None
    def find_login_token(self, token_hash: str) -> str | None   # 有效则返回 user_id
    def delete_login_token(self, token_hash: str) -> None
    def list_login_tokens(self) -> list[LoginToken]   # 最新的在前，排查用

@dataclass(frozen=True)
class LoginToken:                    # 只给排查看，不含完整哈希
    hash_prefix: str                 # 哈希的前几位，足以区分不同令牌
    user_id: str
    created_at: datetime
    expires_at: datetime

class FeedbackStore(Protocol):       # 讲解 / 题目的反馈（D-20）
    def add_feedback(self, user_id: str, kind: str, message: str, chapter: str | None,
                     exercise_id: str | None, code: str | None, last_result: str | None) -> int
    def list_feedback(self, user_id: str | None = None,
                      status: str | None = None) -> list[Feedback]   # 新的在前
    def resolve_feedback(self, feedback_id: int, reply: str) -> None  # 标记已处理并写回复

class ResultStore(Protocol):         # 每道题 / 每个讲解示例最近一次的结果，刷新后恢复（D-21）
    def save_last_result(self, user_id: str, item_id: str, payload: str) -> None  # 覆盖旧的
    def list_last_results(self, user_id: str) -> dict[str, str]   # item_id -> payload
    def clear_last_result(self, user_id: str, item_id: str) -> None

def get_store() -> Store   # Store = ProgressStore + LoginTokenStore + FeedbackStore + ResultStore；根据 DATABASE_URL 选择实现
def database_url(environ=None, secrets=None) -> str   # 唯一决定连哪个数据库的地方：环境变量 → secrets → 本地 SQLite
```

- 实现使用 **SQLAlchemy 2.x Core**：开发时 `DATABASE_URL=sqlite:///data/progress.db`，
  部署时换成 Neon 的 `postgresql://...`（自动改用 psycopg 3 驱动，连接前 pre-ping，decisions D-15），业务代码不变。
- 虽然 MVP 只有一个用户，所有方法仍带 `user_id`（MVP 固定为 `"owner"`），以后多用户时不用改接口。
- 状态一旦为 `solved` 不会因为后续失败提交而降级。

#### 数据表

```
attempts
  id             INTEGER PK
  user_id        TEXT
  exercise_id    TEXT
  submitted_at   TIMESTAMP (UTC)
  status         TEXT          -- JudgeStatus 值
  tests_passed   INTEGER
  tests_total    INTEGER
  code           TEXT

progress                       -- (user_id, exercise_id) 唯一
  user_id, exercise_id
  status, attempts, hints_unlocked
  first_solved_at, last_code, draft_code, updated_at

login_tokens
  token_hash     TEXT PK       -- HMAC-SHA256(key=登录密码, 令牌)
  user_id, created_at, expires_at

feedback
  id             INTEGER PK
  user_id, created_at
  kind           TEXT          -- lesson_wrong | lesson_unclear | exercise_wrong | bug | suggestion
  message        TEXT          -- 一句话说明
  chapter        TEXT          -- 章节 id
  exercise_id    TEXT          -- 讲解反馈为 NULL
  code           TEXT          -- 提交时编辑器中的代码（讲解反馈为 NULL）
  last_result    TEXT          -- 最近一次运行 / 验证结果的文字摘要
  status         TEXT          -- open | resolved
  reply          TEXT, resolved_at

last_results                   -- (user_id, item_id) 唯一
  user_id, item_id             -- item_id：题目 id，或讲解示例 "example-<章节>-<代码 SHA-1 前 12 位>"
  payload        TEXT          -- 题目：JSON {kind: judge|run, code, result}；示例："shown"
  updated_at
```

`payload` 由 app 生成和解析（`app/saved_results.py`），storage 不解析；读不懂的旧数据忽略。
「重置代码」时清除该题的结果。

示例按代码内容而不是位置记录，在讲解中插入新示例不会让「已运行」错位；因此同一章的示例代码不能重复（测试检查）。

命令行：`python -m storage feedback list [--all]`、`python -m storage feedback resolve <id> --reply-file <文件>`、
`python -m storage tokens list`（记住的登录，只显示哈希前几位）；
数据库地址由 `storage.database_url` 决定（顺序：环境变量 `DATABASE_URL` → secrets → 本地 SQLite），
界面传入 `st.secrets`，命令行传入读取的 `.streamlit/secrets.toml`。

「运行」不记录尝试次数；「验证」结果为 `internal_error` 时也不记录。
目前启动时直接建表（`create_all`）；第一次修改表结构前引入 Alembic（见 decisions D-10）。

### 4.7 登录

- 密码存在 `.streamlit/secrets.toml` 的 `app_password`（部署平台上用其 secrets 功能）。
- 用 `hmac.compare_digest` 比较，通过后在 `st.session_state` 标记已登录。
- 连续输错时每次延迟 1 秒，减缓暴力猜测。
- 全局限流：失败次数由整个进程共享（所有会话共用），连续 5 次失败后锁定 15 分钟，锁定期间正确密码也拒绝；登录成功清零。
  进程重启后计数清零（只有作者自用，可以接受）。
- 密码少于 16 位时应用拒绝启动。
- 界面上的错误只显示简短中文，异常详情（可能含服务器路径）只写日志；题库中有坏题时跳过并提示文件夹名。
- 没有配置密码时应用拒绝启动（而不是默认放行）。
- 记住登录（decisions D-11）：登录成功后生成 32 字节随机令牌，写入浏览器 cookie `java_gym_login`
  （30 天，`SameSite=Strict`，HTTPS 下加 `Secure`）；数据库只存 `HMAC-SHA256(密码, 令牌)`，
  所以改密码会使所有已记住的登录失效。页面加载时读 `st.context.cookies` 验证。「退出登录」删除令牌并清除 cookie。
  Streamlit 不能直接写 cookie，用 `st.iframe` 运行一小段同源脚本写入，因此 cookie 不能设为 HttpOnly。

### 4.8 在共享服务器上访问

Streamlit 只监听 `localhost`，在自己电脑上用 SSH 隧道访问：
`ssh -L 8501:localhost:8501 <用户名>@<服务器地址>`，然后浏览器打开 `http://localhost:8501`。

## 5. 题目数据格式（摘要）

完整规范见 [`exercises/README.md`](../exercises/README.md)。

```
exercises/ch01-03-even-or-odd/
├── task.md            # 中文题目描述
├── starter/
│   └── Solution.java  # 初始代码：能编译，但测试不通过
├── solution/
│   └── Solution.java  # 参考答案：全部测试通过
├── SolutionTest.java  # JUnit 5 测试，至少 4 个，含边界情况
├── hints.md           # 恰好 3 级提示
└── meta.yaml          # 标题、章节、顺序、难度、知识点
```

## 6. 非目标（MVP 不做）

- 多用户注册、找回密码、OAuth、付费
- 沙箱隔离（开放给他人前必须完成，考试后做）
- AI 提示（第 6 阶段）
- 读取标准输入（`Scanner(System.in)`）的题目
- 多文件项目、package、Maven/Gradle 题目
- 排行榜、社区、讨论区、题解
- 移动端适配、国际化（MVP 界面只有中文）
- 并发判题队列（单用户同步判题即可）
- 管理后台（题目以文件形式维护，用 subagent 生成和检查）
