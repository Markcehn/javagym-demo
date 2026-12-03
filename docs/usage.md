# 使用说明

## 在命令行里判题

所有命令都在项目根目录下运行：

```bash
cd ~/javagym
```

### 判自己的代码

```bash
# 复制初始代码到 home 目录作答（不要直接改题库里的文件）
cp exercises/ch01-01-coin-jar/starter/Solution.java ~/Solution.java
nano ~/Solution.java          # Ctrl+O 回车保存，Ctrl+X 退出

# 判题：python -m judge run <题目ID> <代码文件>
.venv/bin/python -m judge run ch01-01-coin-jar ~/Solution.java
```

结果示例：

```
[failed] 通过 1 / 5 个测试  (1955 ms)
  ✘ 只有 1 角硬币：totalJiao(0, 0, 7) 应该返回 7 ==> expected: <7> but was: <0>
  ✔ 空存钱罐
```

- 第一行：方括号里是结果，后面是中文总结和用时。
- 每个测试一行：✔ 通过，✘ 未通过；`expected` 是应得的值，`but was` 是你的代码实际返回的值。
- 代码里 `System.out.println` 的内容显示在「程序输出」里。

| 结果 | 意思 | 怎么办 |
|---|---|---|
| `passed` | 全部通过 | 做下一题 |
| `failed` | 能运行，但有答案不对 | 看 ✘ 行，对比 expected 和 but was |
| `compile_error` | 语法错误 | 看「编译输出」，`Solution.java:5` 表示第 5 行 |
| `signature_error` | 方法名、参数或返回类型与题目要求不一致 | 对照 task.md 中的方法签名 |
| `timeout` | 运行超过 5 秒，多半是死循环 | 检查循环条件 |
| `internal_error` | 判题系统出错 | 不是你的代码的问题，需要排查系统 |

### 检查题目本身（出题后使用）

```bash
.venv/bin/python -m judge check ch01-01-coin-jar   # 一道题
.venv/bin/python -m judge check --all              # 全部题目
```

`OK` 表示参考答案全部通过、初始代码未通过、测试不少于 4 个；`FAIL` 会列出原因。

## 在浏览器里做题（共享服务器 + SSH 隧道）

第一次使用：设置登录密码（`secrets.toml` 不会进 git）。

```bash
cd ~/javagym
cp .streamlit/secrets.toml.example .streamlit/secrets.toml
nano .streamlit/secrets.toml        # 把 app_password 改成你自己的长密码
```

每次使用：

1. 在服务器的 tmux 里启动界面（端口和监听地址已写在 `.streamlit/config.toml`）：
   ```bash
   cd ~/javagym && .venv/bin/streamlit run app/main.py
   ```
2. 在**自己的 Mac** 上另开一个终端窗口，建立 SSH 隧道并保持窗口开着：
   ```bash
   ssh -L 8501:localhost:8501 <用户名>@<服务器地址>
   ```
3. 浏览器打开 `http://localhost:8501`，输入密码。

停止界面：在运行 streamlit 的窗口按 `Ctrl+C`。
若提示 8501 端口被占用，说明另一个界面还在运行（或被其他人占用），先停掉旧的。

## 更新云端（Streamlit Community Cloud）

- `git push` 后云端自动拉取新代码，但只重新加载 `app/` 里的文件。
  改了 `catalog/`、`judge/`、`storage/` 后，要在应用页面右下角 **Manage app → ⋮ → Reboot app**，否则会出现 ImportError 等旧代码问题。
- 云端 Secrets 必须有 `app_password` 和 `DATABASE_URL`（Neon）。没有 `DATABASE_URL` 时会退回云端临时的 SQLite，
  重启或休眠后进度和「记住登录」都会丢失（日志里有警告 `DATABASE_URL is not set`）。

## 反馈

在讲解页或题目上点「反馈」提交；侧栏「💬 我的反馈」看处理状态和回复。
对 Claude 说「处理反馈」，它会按 CLAUDE.md 的流程处理。

要在服务器上读到**云端**提交的反馈，本机 `.streamlit/secrets.toml` 要加一行与云端 Secrets 相同的
`DATABASE_URL = "postgresql://..."`（这个文件不进 git）。没有这一行时读的是本地 SQLite。

```bash
cd ~/javagym
.venv/bin/python -m storage feedback list          # 未处理的反馈
.venv/bin/python -m storage feedback list --all    # 全部
.venv/bin/python -m storage tokens list            # 数据库里记住的登录（排查"记住登录"用）
.venv/bin/python -m storage feedback resolve 3 --reply-file reply.md   # 标记 #3 已处理并写回复
```

## tmux

项目在 tmux 会话 `gym` 中运行。按键前缀是 `Ctrl+b`（先按它、松开，再按下一个键）。

| 操作 | 按键 / 命令 |
|---|---|
| 左右分屏 | `Ctrl+b` `%` |
| 上下分屏 | `Ctrl+b` `"` |
| 切换窗格 | `Ctrl+b` 方向键 |
| 放大 / 还原当前窗格 | `Ctrl+b` `z` |
| 滚动查看输出 | `Ctrl+b` `[`，`q` 退出 |
| 脱离会话（程序继续运行） | `Ctrl+b` `d` |
| 重新连接 | `tmux attach -t gym` |
