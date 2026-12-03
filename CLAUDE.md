# CLAUDE.md

原创 Java 编程练习平台（工作名 Java Gym）。规格见 `docs/spec.md`，阶段计划见 `docs/roadmap.md`。
**只做 roadmap 当前阶段的事；进入下一阶段前停下来等作者确认。**

## 与作者协作

- **始终用中文回复作者**（包括状态汇报和总结）。
- 作者是编程初学者。**每一步操作（运行命令、建/改文件）之前，先用中文简单说明：在做什么、为什么这样做。**
- 解释要具体、短，避免堆砌术语；第一次出现的术语顺带一句解释。
- 下载、安装、删除文件、git 提交这类操作，先说明并征得同意。
- 出现失败或测试不过，如实说明并贴出关键输出，不要掩盖。

## 节省额度

- 回复简洁，不重复已说过的内容；除非作者要求，不贴大段代码，只说改了什么。
- 只读取任务需要的文件和段落。
- 改动后只跑相关测试；阶段结束时再跑全部。
- code-reviewer 只在每个阶段提交前用一次；小改动不复查。
- 出题按课程进度分批，每批不超过 5 道。
- 不确定的地方先问作者，不要多方案试错。
- 每个阶段提交后，提醒作者开新会话。
- **禁止使用无头浏览器（chrome/chromium）截图或检查页面**（曾残留上百个进程，导致服务器进程数满、作者无法登录）。界面效果由作者在网站上确认。
- 预览服务器等后台进程用完立即关闭（连同子进程）；**任务结束前用 `ps -u $USER -o pid,cmd` 检查自己没有残留的后台进程**。
  （`.claude/settings.json` 中的 Stop hook 会在每次回复结束时自动 `pkill` chrome 进程，作为兜底。）
- 后台 agent 同时最多 2 个。

## 运行环境

- 共享 Linux 服务器，Ubuntu 24.04，**无 sudo**，一切装在 home 目录 / 项目目录内。
- `javac` 17.0.15（编译）、`java` 21.0.7（运行）、Python 3.12.3。
- Python 依赖只装在项目虚拟环境 `.venv`：始终用 `.venv/bin/python`、`.venv/bin/pip`、`.venv/bin/pytest`，不要 `pip install --user`，不要用系统 pip。
- 第三方 jar 放 `vendor/`（不进 git）。

## 技术栈

- 界面：Streamlit + streamlit-ace
- 判题：`javac --release 17` + JUnit 5（junit-platform-console-standalone jar）
- 存储：SQLAlchemy 2.x Core；开发 SQLite，部署 Postgres（通过 `DATABASE_URL` 切换）
- 配置文件：YAML（PyYAML）
- 测试：pytest

## 目录约定

| 目录 | 职责 | 规则 |
|---|---|---|
| `exercises/` | 题库数据 | 每题一个文件夹，格式见 `exercises/README.md` |
| `catalog/` | 读取题库 | 不依赖其他业务模块 |
| `judge/` | 判题 | 只有两个入口：`run_submission(exercise_id, code) -> JudgeResult`（判题）、`run_program(code) -> RunResult`（只运行 main）；**不得 import streamlit** |
| `storage/` | 进度存储 | `ProgressStore` 接口 + 实现；**不得 import streamlit** |
| `app/` | Streamlit 界面 | 只调用 catalog / judge / storage 的公开接口，不直接读题目文件、不直接写 SQL、不直接调用 javac |
| `tests/` | pytest | |
| `docs/` | 规格、计划、决定 | 接口或格式变了要同步更新 spec；重要决定记入 `decisions.md` |

依赖方向：`app → catalog / judge / storage`，`judge → catalog`。禁止反向依赖。

## 判题硬性规则

- 编译一律 `javac --release 17 -encoding UTF-8`，保证与云端结果一致。不要用 Java 18+ 的语法或 API。
- 用户类名固定为 `Solution`，默认包（无 `package`）；测试类为 `SolutionTest`。
  题库中初始代码为 `starter/Solution.java`，参考答案为 `solution/Solution.java`（文件名与类名一致）。
- 每次判题在独立临时目录中进行，`finally` 中清理。
- 运行超时 5 秒（杀整个进程组），输出截断，限制见 spec 4.4，集中在 `judge/config.py`。
- 所有外部命令用 `subprocess` 参数列表形式调用，**不用 `shell=True`**。

## 编码规范

- Python 3.12，全部函数加类型注解；跨模块传递的数据用 `@dataclass(frozen=True)`。
- **代码注释、docstring、标识符、日志、提交信息：英文。界面文字、题目内容、提示、给作者的说明：中文。**
  例外：题目初始代码 `starter/Solution.java` 里给学习者的分步引导注释用中文（见 `exercises/README.md` 第 5 节）。
- 路径用 `pathlib.Path`；不硬编码绝对路径，路径从项目根目录或配置推导。
- 密码、API Key 只放 `.streamlit/secrets.toml` 或环境变量，绝不进 git。
- 小函数、早返回；不为将来可能的需求提前写抽象（接口除外：storage 和 judge 的接口是有意设计的）。
- Java 题目代码：4 空格缩进，英文标识符，测试用 `@DisplayName` 写中文名。

## 每次改动后

1. 运行 `.venv/bin/pytest -q`，必须全绿后才算完成。
2. 改了题目：运行 `.venv/bin/python -m judge check <exercise_id>`。
3. 用中文简要告诉作者改了什么、测试结果如何。

## 每个阶段提交前

1. 用 subagent `code-reviewer` 审查本阶段新写或修改的代码。
2. 把审查结果（必须改 / 建议改 / 可以不改）交给作者，由作者决定改哪些。
3. "必须改"的问题修复后（或作者明确决定暂不修复并说明理由），pytest 全绿，再提交 git。

## 出题

- 新题用 subagent `exercise-author` 编写，再用 `exercise-checker` 验收；checker 不通过不得入库。
- 题目必须原创：不得复制或改写 CodeGym 等现有平台的题目、故事、文案。

## 处理反馈

作者说「处理反馈」时（这句话即同意本流程中的修改、提交和推送）：

1. `.venv/bin/python -m storage feedback list` 读取未处理的反馈（先确认输出第一行连的是云端 Neon，不是本地 SQLite；
   若是本地，告诉作者在 `.streamlit/secrets.toml` 加 `DATABASE_URL`）。
2. 逐条处理，**先验证再动手，不要直接照做**：实际编译运行附带的代码或讲解中的程序（`javac --release 17`），
   对照 Java 规则、题目 task.md / 测试、讲解原文判断。
   - **反馈成立**（讲解有误、题目有误、程序 bug）：修复；改了题目要 `judge check`，改了讲解要跑 `tests/test_lessons.py`。
     回复写明错在哪、改了什么。
   - **反馈不成立**：不改动。回复用初学者能懂的话解释为什么原内容是对的、理解偏差在哪里，最好附一个能运行的小例子及其真实输出。
   - **讲解不清楚**：改进对应讲解（换说法、补例子或图示），回复说明改了哪里。
   - **偏好问题或无法确定**：不改动、不标记，列出来问作者。
3. 已处理的逐条标记：把回复写进临时文件，`.venv/bin/python -m storage feedback resolve <id> --reply-file <文件>`。
4. `.venv/bin/pytest -q` 全绿后，一起提交并推送（这类修复不需要 code-reviewer）。
5. 最后用中文汇总：修复几条、不成立几条及原因、需要作者决定几条（逐条列出），以及是否需要在云端 Reboot。

## 常用命令

给作者的命令里项目路径写 `~/javagym`。命令行用法见 `docs/usage.md`。

```bash
.venv/bin/pytest -q                                   # 跑全部测试
.venv/bin/python -m judge check --all                 # 验证全部题目
.venv/bin/python -m storage feedback list             # 未处理的反馈（--all 看全部）
.venv/bin/python -m storage tokens list               # 记住的登录令牌（排查用）
.venv/bin/streamlit run app/main.py --server.address localhost   # 启动界面
```
