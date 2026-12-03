# Java Gym 路线图

每个阶段结束时：`pytest` 全绿、提交一次 git、由项目作者确认后再进入下一阶段。

## 第 0 阶段：规划

- [x] docs/spec.md、docs/roadmap.md、CLAUDE.md、exercises/README.md
- [x] subagent：exercise-author、exercise-checker
- [x] 作者确认规格（决定见 decisions.md），下载依赖

## 第 1 阶段：判题引擎 `judge/` + `catalog/`

目标：不依赖界面，在命令行就能判题。

- [x] `.gitignore`、`pyproject.toml`、`requirements.lock`、创建 `.venv` 并安装依赖
- [x] 加入 Python 包后 `pip install -e .`
- [x] 下载 JUnit console standalone 1.14.4 到 `vendor/`，核对 SHA-256（见 vendor/README.md）
- [x] `catalog/`：读取 `chapters.yaml` 和题目文件夹，校验格式（缺文件、提示不是 3 条等直接报错）
- [x] `judge/`：`run_submission()`，按 spec 4.3 / 4.4 实现临时目录、两步编译、5 秒超时、输出截断、清理
  （注意：XML 报告里 `testcase name` 是方法名，中文 `@DisplayName` 在 `<system-out>` 的 `display-name:` 行）
- [x] 命令行工具：
  - `python -m judge run <exercise_id> <file.java>`：判一份代码
  - `python -m judge check <exercise_id|--all>`：Solution 必须 PASSED，Starter 必须 FAILED（供 exercise-checker 使用）
- [x] 1 道样例题 `ch01-01-coin-jar`（存钱罐）用来跑通流程
- [x] `tests/test_judge.py`：
  - 参考答案 → PASSED，通过数 = 总数
  - Starter → FAILED（不是 COMPILE_ERROR）
  - 死循环 → TIMEOUT，且在约 5 秒内返回，进程被杀掉
  - 疯狂打印的死循环 → TIMEOUT，输出被截断
  - 语法错误 → COMPILE_ERROR，有错误信息
  - 方法签名不对 → SIGNATURE_ERROR
  - 判题后临时目录已被删除
  - 不存在的题目 / 找不到 jar → INTERNAL_ERROR
- [x] `tests/test_catalog.py`：所有题目格式合法

**完成标准**：`pytest` 全绿；`python -m judge check --all` 通过。

遗留到第 2 阶段：测试结果的显示顺序与 SolutionTest.java 中的书写顺序不一致（JUnit 默认排序）。

## 第 2 阶段：界面 `app/`（已完成）

分两步做。每步完成后作者在浏览器里预览，提出意见后再继续。

### 2a 最简可用版

- [x] 登录页（spec 4.7）+ `.streamlit/secrets.toml.example`
  （共享服务器 是多人共享服务器，`localhost` 端口同一台机器上的其他用户也能连，所以预览版也要密码）
- [x] 选题：按章节列出题目
- [x] 题目页：题目描述、streamlit-ace 编辑器（初始代码）、提交按钮
- [x] 结果区：判题状态、通过 x / y、每个测试 ✅/❌ 和原因、编译错误信息
- [ ] 在 共享服务器 启动 + SSH 隧道预览

### 2b 按作者意见完善

作者预览 2a 后的意见：

- [x] 做题页改为上下布局：上方「题目 / 要求」标签页，下方全宽编辑器（≥ 20 行，标签 Solution.java、行号、Java 高亮、浅色主题、自动缩进）
- [x] 工具栏（带图标）：运行（只执行 main，D-9）、验证（判题）、提示（三级，逐级解锁）、重置代码（需确认）
- [x] 「要求」清单 3~5 条，验证后每条 ✅/❌（D-8）；更新 exercises/README.md 和 ch01-01
- [x] 结果区：先一句大字带颜色的结论，再展开细节；编译错误和异常行在编辑器中标出
- [x] 刷新不丢登录（cookie 令牌，D-11）和代码（草稿自动保存，D-10）
- [x] 左侧栏只放章节和题目列表，显示每题完成状态
- [x] 作者预览 2b 并确认（7 项全部正常）

### 2c 按作者意见完善

- [x] 正文和表格字体放大，标题不变
- [x] 结果区移到编辑器上方，固定高度、框内滚动，第一行大字结论
- [x] 初始代码改为中文分步引导注释（D-13）；更新 exercises/README.md、exercise-author、ch01-01
- [x] 自动检查：停止输入后后台编译，编辑器中波浪线 + 行号标出错误（D-12）
- [x] 刷新或点按钮后保持滚动位置（D-12）
- [x] 作者预览 2c 并确认（6 项全部正常）

### 2d 按作者意见完善

- [x] 提示可展开/收起，默认收起
- [x] 题目区固定高度、内部滚动；结果框降为 220 像素，编辑器尽量不用滚动就能看到
- [x] 自动检查：服务器编译等待缩短到约 1 秒；浏览器即时检查括号、字符串、注释（D-14）
- [x] 同一行只画一条整行波浪线，只提示该行第一个错误
- [x] 第 2 阶段收尾：code-reviewer 审查 → 修复第 1、2、3、4、5、9 条并补测试 → 提交
- [x] ~~待处理 #7 / #13~~ → 移到第 3 阶段部署前处理（第 2 阶段审查第 6 条）

**完成标准**：能登录、做完样例题并看到"通过"；作者认可界面。

## 第 3 阶段：自用云端版（D-7）（下一阶段）

- [ ] 先给作者「自用云端版最低安全措施」方案，作者确认后再动手。方案中必须包含（部署前必做）：
  - [x] 界面不显示服务器绝对路径：待处理 #7，以及第 2 阶段审查第 6 条新增的两处
    （`judge/program.py` 的 `运行系统出错：{exc}`、`app/main.py` 的 `题库读取失败：{error}`）；
    同时决定 #13 中"坏题"是整体报错还是跳过并提示 → 界面跳过并提示，`judge check` 仍严格
  - [x] 全局登录限流（第 2 阶段审查第 7 条）：现在每次输错只让当前会话等 1 秒，并发会话可绕过；
    改为进程级或数据库中统计失败次数，连续失败后锁定一段时间；要求足够长的密码
  - [x] 浏览器不显示 Python 报错详情（`client.showErrorDetails = "none"`，第 2 阶段审查第 5 条，已完成）
- [ ] 选平台并部署：Streamlit Community Cloud + Neon Postgres（D-15，JUnit jar 进仓库 D-16）
- [ ] 云端 JDK 21（SCC 为 Debian trixie，无 JDK 17 包）+ `javac --release 17`，判题结果与 共享服务器 一致（D-15 更正）
- [ ] 部署和更新题目的步骤写进 `docs/usage.md`

**完成标准**：作者在任何电脑上通过网址登录、做题、看到结果。

## 进度 `storage/`（原第 4 阶段，大部分已在 2b 完成；剩余两项以后做）

- [x] `ProgressStore` 接口 + SQLAlchemy 实现（SQLite）——提前在 2b 完成（D-10）
- [x] 界面接入：完成状态、尝试次数、提示解锁、草稿自动保存
- [x] `tests/test_storage.py`（用临时 SQLite 文件）：尝试次数累加、solved 不降级、提示最多 3 级、重启后数据还在
- [ ] 第一次修改表结构前引入 Alembic，对已有数据库 `alembic stamp`
- [ ] 云端数据放持久化磁盘或托管数据库，按第 3 阶段所选平台决定；备份

**完成标准**：重启应用后进度、提示、草稿都还在。

## 第 4 阶段：内容生产 —— 讲解课 + 课程题库（D-18）（进行中）

原「第 4 阶段：进度 storage」中剩余两项（Alembic、云端备份）移到「以后」处理。

- [x] topic map（私有规划文件，未包含在公开版）：知识点按课程进度排序，标注课程、讲次、FoP 监督练习 1（CW47）「可能」
- [x] 讲解课：`exercises/lessons/chNN.md` 格式、`catalog.get_lesson()`、讲解页（小测验）、侧栏先讲解后练习
- [x] `tests/test_lessons.py`：完整程序用 Java 17 编译运行，核对运行结果和猜输出答案
- [x] 样例讲解 ch01「变量与基本类型」
- [ ] 作者预览讲解页和样例，提出意见
- [ ] 按 topic map 分批：每批 1 个知识点 = 1 篇讲解 + 3~5 道练习（exercise-author → exercise-checker）

## 持续：课程题库（边学边加，D-6）

- [ ] 课程题（D-25）：按讲次 L01 → L03 改编 ItI / FoP 原题、Quiz 改选择题、综合练习、隐藏重复原创题；仅在私有仓库

- [ ] 作者提供两门课的主题列表 → 按课程进度定章节（替代原「第一章 10 题」计划，保留样例题 ch01-01）
- 每批不超过 5 道：exercise-author 出题 → exercise-checker 验收 → 作者试做
- 题型贴近作业和上机考试；原创题全部原创；课程原题改编为私有课程题（D-25）
- 待定：若考试需要读标准输入、多个类，或与游戏项目相关的面向对象练习，先改 spec 再出题

## 以后：讲解与游戏化（作者需求，未排期，现在不做）

- 每个知识点配通俗易懂、可互动、游戏化的讲解（题目之外）
- 轻量游戏化：经验值、等级、连续学习天数、章节解锁、错题回炉、限时模拟考试
- 依赖第 4 阶段的进度存储；排期时再定具体做法

## 考试后（暂缓，D-6 / D-7）

- **判题沙箱**（开放给他人前必须）：判题拆成独立服务，在容器里运行（无网络、只读文件系统、CPU/内存/进程数限制、非 root）。
  必须解决 spec 4.5「已知限制」中的全部 4 项（第 1 阶段代码审查第 3、5、11 条）：
  - [ ] 判题启动的所有进程（包括用 `setsid` 脱离进程组的）在结束时一并销毁，不再多等、不留读线程
  - [ ] 一次提交的总内存有硬上限（不只是 JVM 堆）
  - [ ] 磁盘写入有上限（只读文件系统 + 大小受限的临时目录，或 `RLIMIT_FSIZE`）
  - [ ] 报告目录放在用户代码无法写入的位置，并核对报告中的测试名与预期一致，防止伪造"全部通过"
- 多用户注册与权限、托管 Postgres（`DATABASE_URL`）、备份与日志
- AI 提示：在三级固定提示之后增加"根据我的代码给提示"，独立模块 `tutor/`，可开关、有调用次数限制，API Key 放 secrets
- 商业化：付费、学习统计、题目版本管理、更多章节

## 待处理（第 1 阶段代码审查，暂不修复）

以下问题已确认存在、影响较小，作者决定以后处理。编号对应第 1 阶段审查报告。

- [ ] **#4 临时目录删除失败时没有提示**：`shutil.rmtree(..., ignore_errors=True)` 会静默忽略失败（例如用户代码把子目录设成只读）。
  方案：用 `onexc` 遇到权限错误先 `chmod` 再重试，仍失败则写日志。
- [x] **#7 界面可能看到服务器绝对路径**（第 3 阶段已修复）：`CatalogError` 的消息（含绝对路径）直接放进 `JudgeResult.message`；测试失败信息没有经过路径脱敏。
  方案：给用户的 message 只写一句中文，详情写日志；失败信息也做脱敏。对外开放前必须处理。
- [ ] **#10 全部通过时，用户打印 "Test run finished after " 会截掉其后的输出**；失败汇总超过 1 MB 时汇总会混进「程序输出」。
  方案：只在 JUnit 退出码非 0 时剥离汇总。
- [ ] **#12 同一章两道题可以有相同序号**，排序不确定。方案：`list_exercises` 检查 (chapter, order) 是否重复。
- [ ] **第 2 阶段审查 #8 存储"先读后写"**：两个标签页同时操作时尝试次数可能少算，
  首次同时写入同一题可能触发主键冲突报错。方案：次数用 SQL 表达式 `attempts + 1`，插入改用 `ON CONFLICT DO UPDATE`。
- [ ] **第 2 阶段审查 #11**：`app/main.py` 中 `TASK_BOX_HEIGHT` 等常量放到文件开头；`app/__init__.py` 说明补上 storage。
- [ ] **第 2 阶段审查 #12**：编译错误摘要用反引号包住 javac 消息，消息含反引号时显示错乱（`app/results.py`）。
- [ ] **第 2 阶段审查 #13**：「运行」异常时，编辑器标记的说明取 stderr 第一行，若程序先打印过 stderr 内容则说明不对（`app/feedback.py`）。
- [ ] **#13 小细节**：`EXERCISE_ID` 改用 `re.fullmatch`；`JAVA_GYM_RUN_TIMEOUT` 不是数字时给出友好报错；
  题库中只要一道题格式错误，`list_exercises()` 就整体报错（目前是有意的严格模式，界面阶段需决定是否改为跳过坏题并提示）。
- [ ] **第 4 阶段审查 #6 反馈长度只在浏览器限制**：500 字上限只在输入框（`app/user_feedback.py`），
  `add_feedback`（`storage/sql.py`）不检查。改成多用户前在服务器端加检查。
- [ ] **第 4 阶段审查 #7 「先删再插」覆盖保存**：`save_last_result`（`storage/sql.py`）两个标签页同时保存同一题时，
  Postgres 上可能主键冲突报错。方案同第 2 阶段 #8：改用 `ON CONFLICT DO UPDATE`。
- [ ] **第 4 阶段审查 #8**：`app/user_feedback.py` 在 import 时用 `assert` 检查标签表，`python -O` 下会被跳过；挪到测试里。
- [ ] **第 4 阶段审查 #9**：同一章两道题代码一字不差时，编辑器错误标记可能显示到另一道题上（`app/page_helper.js` 按代码指纹分配）。
- [ ] **第 4 阶段审查 #10**：`catalog/lessons.py` 从 `catalog/loader.py` 导入下划线开头的函数，可改成包内公开的辅助函数。

---

## 依赖清单

已安装的确切版本：Python 见 `pyproject.toml` / `requirements.lock`，jar 见 `vendor/README.md`。
选版本规则：只用发布满两周的版本（pip 安装时加 `--uploaded-prior-to`）。

| 依赖 | 用途 | 安装位置 |
|---|---|---|
| JUnit Platform Console Standalone 1.14.4（JUnit 5.14.4） | 运行测试；单个 jar 已包含 Jupiter API 和引擎 | `vendor/`，从 Maven Central 下载并核对 SHA（见 vendor/README.md） |
| streamlit | 界面 | `.venv` |
| streamlit-ace | 代码编辑器组件 | `.venv` |
| PyYAML | 读 meta.yaml / chapters.yaml | `.venv` |
| SQLAlchemy 2.x | 存储层（SQLite / Postgres 通用） | `.venv` |
| alembic | 数据库迁移（第 3 阶段） | `.venv` |
| pytest | 测试 | `.venv` |
| psycopg[binary] 3.3.6 | Postgres 驱动（云端 Neon，D-15） | `.venv` |
| ruff（可选） | 代码格式化与检查 | `.venv` |

系统已有、不需要下载：javac 17.0.15、java 21.0.7、Python 3.12.3（自带 venv 和 sqlite3）。
