# 题目格式规范

本文件是题库格式的**唯一标准**。`catalog/` 按此校验，`exercise-author` 按此出题，`exercise-checker` 按此验收。

## 1. 目录与命名

```
exercises/
├── README.md
├── chapters.yaml
├── lectures.yaml
└── <exercise_id>/
    ├── task.md
    ├── starter/
    │   └── Solution.java
    ├── solution/
    │   └── Solution.java
    ├── SolutionTest.java
    ├── hints.md
    └── meta.yaml
```

- `exercise_id` = 文件夹名，格式 `chNN-MM-<slug>`，例如 `ch01-03-even-or-odd`
  - `NN`：章节号两位数；`MM`：章内序号两位数；`slug`：英文小写，单词用 `-` 连接
- 上面六个文件（含两个子文件夹里的 `Solution.java`）**缺一不可**，不允许其他文件或文件夹。

### chapters.yaml

```yaml
- id: ch01
  title: Java 基础
  order: 1
  description: 变量、类型、运算、条件判断与循环
```

### lectures.yaml

每讲的主题，侧栏按讲次分组时作为组标题（「第 1 讲 · 入门」）。第 n 讲 = ItI Ln 和 FoP Wn。

```yaml
- number: 1
  title: 入门
```

## 2. meta.yaml

```yaml
id: ch01-03-even-or-odd      # 必须等于文件夹名
title: 奇数还是偶数           # 中文，界面显示
chapter: ch01                # 必须存在于 chapters.yaml
order: 3                     # 章内排序，等于 id 中的 MM
difficulty: 1                # 1 = 入门，2 = 进阶，3 = 挑战
topics: [取模运算, if 语句]   # 1~4 个中文知识点
version: 1                   # 改动测试或答案时 +1
requirements:                # 3~5 条，界面「要求」标签页显示，验证后每条显示 ✅/❌
  - text: 偶数返回 "偶数"     # 中文，一句话说明要满足什么
    tests: [positiveEven, zero, minValue]   # 对应的测试方法名（SolutionTest.java 中）
  - text: 奇数返回 "奇数"
    tests: [positiveOdd]
  - text: 负数也能正确判断
    tests: [negativeOdd]
```

字段全部必填，不允许多余字段。

`requirements` 规则：

- 3~5 条，按题目从易到难排列；每条至少对应 1 个测试方法。
- **每个测试方法恰好属于一条要求**（不能遗漏，也不能重复）。`catalog` 检查方法名存在，
  `python -m judge check` 检查实际运行的测试与要求一一对应。
- 写成学习者能看懂的目标（"空字符串返回 0"），不要写测试实现细节。

## 3. task.md（中文题目描述）

固定结构：

```markdown
# 奇数还是偶数

（1~3 段背景与任务说明）

## 任务

实现方法 `public static String parity(int n)`：……

## 示例

| 输入 | 返回 |
|---|---|
| `parity(4)` | `"偶数"` |
| `parity(-3)` | `"奇数"` |

## 注意

（边界情况说明，可选）
```

- 必须写清楚**方法签名**（与 Starter 完全一致）、输入范围、返回值。
- 测试会检查的边界情况（负数、0、空字符串等），描述里必须提到，不能"偷袭"。
- 不出现答案代码。

## 4. Java 文件通用规则

- **类名一律是 `Solution`**，文件名一律是 `Solution.java`，文件名与类名始终一致：
  初始代码放 `starter/Solution.java`，参考答案放 `solution/Solution.java`，用子文件夹区分。
  判题时用户代码同样保存为 `Solution.java`。
- 默认包：**不写 `package`**。
- 只能使用 Java 17 及以下的语法和 API（`javac --release 17`）。
- 只用 `java.lang`、`java.util`、`java.math`；不读写文件、不联网、不用 `Scanner(System.in)`、不调用 `System.exit`。
- 题目以 **`public static` 方法** 为单位，测试直接调用方法并检查返回值。
  需要练习输出时，方法返回 `String`，而不是直接打印。
- 4 空格缩进，标识符英文。

## 5. starter/Solution.java（初始代码）

- 与参考答案的方法签名**完全一致**。
- **必须能编译**（让初学者看到的是"测试没通过"，而不是编译错误）。
- 方法体用占位返回值（`return 0;`、`return "";`、`return false;`）。
- 方法体内写**中文分步引导注释**：`// 第 1 步：……`、`// 第 2 步：……`，一般 2~5 步，
  按解题顺序说明每一步做什么、用什么知识点。**只给思路，不给答案代码**：
  不写出完整表达式（如 `yuan * 10 + wuJiao * 5`），也不比 hints.md 的提示 3 更具体。
- `main` 方法里的注释同样用中文。
- 占位实现**必须让至少一个测试失败**（通常应全部失败）。
- **要有 `main` 方法**，调用目标方法并打印一个示例结果，供界面的「运行」按钮使用；测试不依赖它。

```java
public class Solution {

    public static String parity(int n) {
        // 第 1 步：用取模运算 % 求出 n 除以 2 的余数
        // 第 2 步：根据余数判断奇偶，注意负数取模的结果可能是负的
        // 第 3 步：返回 "偶数" 或 "奇数"
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(parity(4)); // 应该输出 偶数
    }
}
```

## 6. solution/Solution.java（参考答案）

- 必须通过**全部**测试。
- 只用本章及之前学过的知识点（第一章不用数组、集合、String.format 以外的高级 API）。
- 代码清晰，可以作为讲解示范；注释用英文（不展示给学习者）。

## 7. SolutionTest.java（JUnit 5 测试）

- 类名 `SolutionTest`，默认包，只依赖 JUnit Jupiter（`org.junit.jupiter.api.*`、`org.junit.jupiter.params.*`）。
- **至少 4 个测试方法**，必须覆盖：
  1. 题目示例中的普通情况
  2. 边界情况（0、负数、最小/最大值、空字符串、区间端点等，按题目选择）
  3. 至少一个**题目示例中没有出现**的输入，防止照抄示例硬编码答案
- 每个测试加 `@DisplayName("中文说明")`，界面直接显示这个名字。
- 断言带中文失败信息：`assertEquals(expected, actual, "parity(0) 应该返回 \"偶数\"")`。
- 结果必须确定：不用随机数（或固定种子）、不依赖时间、不依赖执行顺序。
- 测试本身应在 1 秒内跑完；判题的 5 秒超时用来抓用户代码的死循环。
- `@ParameterizedTest` 中的每组参数算一个测试。

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("正偶数")
    void positiveEven() {
        assertEquals("偶数", Solution.parity(4), "parity(4) 应该返回 \"偶数\"");
    }

    @Test
    @DisplayName("正奇数")
    void positiveOdd() {
        assertEquals("奇数", Solution.parity(7), "parity(7) 应该返回 \"奇数\"");
    }

    @Test
    @DisplayName("零是偶数")
    void zero() {
        assertEquals("偶数", Solution.parity(0), "parity(0) 应该返回 \"偶数\"");
    }

    @Test
    @DisplayName("负奇数（注意 -3 % 2 的结果）")
    void negativeOdd() {
        assertEquals("奇数", Solution.parity(-3), "parity(-3) 应该返回 \"奇数\"");
    }

    @Test
    @DisplayName("int 最小值")
    void minValue() {
        assertEquals("偶数", Solution.parity(Integer.MIN_VALUE), "Integer.MIN_VALUE 是偶数");
    }
}
```

## 8. hints.md（三级提示）

恰好三个二级标题，顺序固定：

```markdown
## 提示 1

方向性提示：该用什么知识点。

## 提示 2

具体思路：关键步骤或容易错的地方。

## 提示 3

接近答案：可以给出关键一行代码或伪代码，但不给完整答案。
```

- 每级提示都比上一级更具体。
- 任何一级都**不能**是完整可提交的答案。

## 9. 讲解（lessons/chNN.md）

每个章节（= 一个知识点，见 `docs/topic-map.md`）一篇讲解：`exercises/lessons/chNN.md`，文件名是章节 id。
界面上一章是**一个页面**：上面是讲解，下面直接是本章全部练习（每道题有自己的编辑器和运行 / 验证），做题时可以往上翻看讲解。
侧栏按讲次分组（讲次 > 章节 > 题目）：点章节名打开讲解页，当前章节下面列出各道练习（也可以单独打开）。

章节在 `chapters.yaml` 登记，除 `id / title / order / description` 外必须写：

- `course`：哪门课讲：`FoP`、`ItI` 或 `both`（两门都有）。页面标题下显示「来源：…」。
- `midterm`：FoP 期中（监督练习 1，CW47）之前 FoP 已讲到的章节写 `true`，页面显示 🎯 期中；否则 `false`。
- `lecture`：最早讲到它的讲次（`docs/topic-map.md` 的「课程 · 讲次」中 ItI Ln / FoP Wn 取较小的 n），
  侧栏把章节放在这一讲下面；`lectures.yaml` 里必须有这一讲的标题。

正文写法：

- Markdown，不写一级标题（页面标题用 `chapters.yaml` 的章节名）；用 `## 1. …` 分小节。
- 中文，术语第一次出现时中英对照，如「变量（variable）」；每篇至少一个生活比喻；篇幅约 5 分钟读完。
- 代码示例用 ```` ```java ````，**代码里的注释一律用中文**（测试会检查：含英文单词的 `//` 注释必须带中文）。
- **示例程序**：完整程序（含 `public static void main`，经典写法，`public class` 任意类名）后面紧跟
  `运行结果：` + ```` ```text ```` 块。页面上**不直接显示**运行结果，而是在代码下方放一个空结果框和「运行」按钮，
  学习者先自己想，点了才显示。测试会用 `javac --release 17` 编译运行，结果块必须和实际输出完全一致（包括最后的换行）。
  只演示一两行的片段可以不写成完整程序（不编译、没有运行按钮）。
- 例子自己编，不照抄课程幻灯片。
- **术语标签**（颜色含义固定，测试只允许这三种）：
  - `:green-background[变量（variable）]`：浅绿 = **概念**（术语第一次出现、下定义的地方）。
  - ``:violet-background[`int`]``：浅紫 = **Java 关键字 / 语法**（关键字、运算符、固定写法）。
  - `:red-background[编译错误]`：浅红 = **常见错误 / 注意**。
  - 只标第一次出现或最关键的地方，一句话最多一两个；标签里不要再出现方括号 `[ ]`（如 `String[]`），否则解析出错。
  - 补充说明（不读也不影响主线的话）用 `:gray[…]` 写成灰字。
- **示意图**：适合画图的概念（流程、变量与内存、引用指向等）用 ```` ```dot ```` 块写 Graphviz 图，页面上居中显示。
  图下用一行 `:gray[…]` 说明怎么看。测试会用 `dot` 检查图的语法和角色名。样式规则：
  - **不写样式**：不要写 `node [...]` / `edge [...]` 默认样式、字体、颜色。页面显示前会自动套上统一样式
    （圆角浅蓝节点、灰色细箭头、统一字体和间距，见 `app/style.py` 的 `DIAGRAM_DEFAULTS`）。
  - **用角色名表示含义**：在节点或箭头上写 `class="角色"`，颜色自动配好。没写角色的节点 = 普通步骤 / 数据（浅蓝）。

    | 角色 | 用在 | 样子 |
    |---|---|---|
    | `box` | 变量盒子，`label="{变量名（类型）\|值}"` | 浅绿圆角格子，名称和值分两格 |
    | `result` | 输出、最终结果 | 白底深灰边 |
    | `error` | 错误、溢出、异常 | 浅红底红边 |
    | `focus` | 这张图最想让人看的那一个（一张图最多一个） | 浅黄底 |
    | `error-path`（箭头） | 出错时走的路 | 红色虚线；要实线时再加 `style=solid` |

  - **两行标签**：节点 `label="名称\n说明"` 会显示成加粗的名称 + 下面灰色小字说明。名称要短，说明不超过一行。
  - 方向用 `rankdir=LR`（从左到右）；≤ 6 个节点；标签用中文；一行只写一条语句。
  - 示例见 `exercises/lessons/ch01.md` 的三张图。
- **小例子**：遇到抽象的规则（如 `x++` 和 `++x` 的区别、复合赋值隐藏的强制转换），紧跟着写一个 ```` ```mini ```` 块，
  把说法变成有过程、有结果的具体例子。页面上显示成米黄底、带「🔍 小例子」标签的静态代码，没有运行按钮。
  - 只写 3~6 行语句（不写 class 和 main），用最简单的数字；每一步用中文注释写出变量的值怎么变化。
  - 最后一行固定写 `// 结果：a = 5，x = 6`（`名字 = 值`，多个用全角逗号 `，` 隔开；字符串和字符带引号，如 `s = "a12"`）。
  - 测试会把小例子放进方法里用 `javac --release 17` 编译运行，逐个打印「结果」里的名字并比对，所以必须能编译、值必须写对。
    测试已自动加 `import java.util.*;`，小例子里直接写 `List`、`ArrayList`、`HashSet` 等短名。
    要演示编译错误时用普通文字或 ```` ```java ```` 片段，不用小例子。
  - 例：

    ````
    ```mini
    int x = 5;
    int a = x++;   // a 拿到旧值 5，然后 x 变成 6
    // 结果：a = 5，x = 6
    ```
    ````
  - 只在「有抽象规则但缺少例子」的地方加；已经有示例程序讲清楚的规则不重复加。
- **重点标注**：要求学习者掌握的点，在对应小节标题下（或那段话后面）单独写一行：
  `⭐ 记住：……` / `⭐ 背下来：……` / `⭐ 会写：……`（全角冒号）。页面显示成一行小提示，并自动附一句鼓励。
  - 记住 = 理解后记住的规则；背下来 = 要逐字记的写法、数值、对照表；会写 = 能不看讲解自己写出代码。
  - 一句话、不超过一行，可用 `代码` 和 **加粗**；每小节最多一条，每章 3~5 条。
  - 作者提供考试、练习、课件时，从中分析出的考点也这样标，末尾注明来源，例如 `⭐ 会写：……（期中考过）`、`（课件重点）`。
- 穿插 **1~2 个**小测验，写在 ```` ```quiz ```` 块里（YAML）：

````
```quiz
kind: output            # output = 猜输出（必须有 code）；choice = 选择题（code 可省略）
question: 下面的程序会打印什么？
code: |                 # 完整程序；正确选项 + 换行 必须等于实际输出（测试会核对）
  public class Boxes { ... }
options:                # 2~4 个，不能重复；猜输出题的选项写成一行
  - "10 10"
  - "10 4"
answer: 2               # 正确选项的序号，从 1 开始
explanation: |          # 为什么，答错时也能看
  ...
```
````

改完运行 `.venv/bin/pytest -q tests/test_lessons.py`。

## 10. 原创性

- 题目、背景故事、示例数据全部原创，不得复制或改写 CodeGym、LeetCode、教科书习题等现有内容。
- 同一知识点可以出多道题，但场景和数据要不同。
- 例外：`exercises/course/` 里的课程题（第 12 节）按作者要求改编两门课的原题，仅自用。

## 11. 入库检查清单

- [ ] 六个文件齐全（含 `starter/Solution.java`、`solution/Solution.java`），`meta.yaml` 字段完整且 `id` = 文件夹名
- [ ] `requirements` 3~5 条，每个测试方法恰好属于一条
- [ ] `starter/Solution.java` 有 `main` 方法，打印一个示例调用的结果
- [ ] task.md 写明方法签名、输入范围、边界情况
- [ ] `starter/Solution.java` 能编译，测试结果为"未通过"（不是编译错误）
- [ ] `solution/Solution.java` 通过全部测试
- [ ] 测试 ≥ 4 个，含边界情况和示例外的输入
- [ ] hints.md 恰好三级，逐级具体，不泄露完整答案
- [ ] 通过 `exercise-checker` 验收

## 12. 私有题（`exercises/course/`）

可选的私有扩展目录（例如作者自用、基于课程作业改编的练习），**不包含在公开版中**；目录不存在时只显示原创题。

```
exercises/course/
├── <exercise_id>/        # 与原创题六个文件完全相同
├── lessons/chNN.md       # 接在 lessons/chNN.md 后面显示：课程 Quiz 改写的选择题、每讲最后的「综合练习」
├── hidden.yaml           # 从练习列表隐藏的原创题
└── order.yaml            # 可选：每章的显示顺序
```

- **保留原题的场景和结构**（人物、类名、方法名照原题）；task.md 仍用中文，类名、方法名、示例数据保持原样。
- 复杂原题拆成若干单文件小题，**每个小题只练一个技能**，每道原题最多 4 个小题；后面的小题可以把前面已写好的类直接给出。
- 编号：章内序号从 **11** 开始（11, 12, …），保证保留下来的原创题（01~10）排在前面当热身。界面显示的是章内顺序号，不是 MM。
- `meta.yaml` 在第 2 节的字段之外**必须**再加两个字段：

```yaml
source: 📘 第 2 讲 练习 3        # 来源，题目标题下显示
private: true
```

- `lessons/chNN.md` 用第 9 节的 quiz / mini / 示例格式；不受「每章 1~2 个小测验」限制。每道题的 `question` 以来源开头，
  例如 `question: 📘 第 1 讲 例题 · 下面的程序会打印什么？`。
- `hidden.yaml`：

```yaml
- id: ch01-01-coin-jar
  reason: superseded          # superseded = 已被课程题替代；out-of-scope = 超出课程范围
  by: [ch01-11-hello-world]   # superseded 时必填，写替代它的课程题；out-of-scope 时写 []
  note: 与课程题练的技能相同、难度相近
```

  隐藏的题不删文件、不删做题记录，`judge check` 仍检查它们；只是不出现在练习列表里。

- `order.yaml`（可选）：`ch01: [ch01-11-hello-world, ch01-01-coin-jar]`。列出的题按列表顺序排在前面，没列出的按 MM 排在后面；
  只能列本章的题。用来把更基础的题（不论原创还是课程题）排在前面。
