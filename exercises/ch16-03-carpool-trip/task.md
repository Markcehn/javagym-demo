# 拼车行程卡片

一个校园拼车小程序把每条行程做成一张卡片，用 `Trip` 类表示：

```java
class Trip {
    String from;      // 起点，不会是 null
    String to;        // 终点，不会是 null
    Integer minutes;  // 预计用时（分钟），司机没填时是 null

    Trip(String from, String to, Integer minutes) { ... }   // 已经写好
}
```

`Solution.java` 里已经写好了 `Trip` 类的属性和构造方法。你要给它补上两个从 `Object` 继承来的方法的**新版本**（重写）。

## 任务

**1. `public String toString()`**：返回卡片上显示的文字。

- `minutes` 不是 `null`：`起点 + " -> " + 终点 + "，" + 分钟数 + " 分钟"`，例如 `"东站 -> 机场，35 分钟"`；
- `minutes` 是 `null`：`起点 + " -> " + 终点 + "，时长未知"`，例如 `"图书馆 -> 体育馆，时长未知"`。

其中 `" -> "` 是「空格、减号、大于号、空格」，`"，"` 是中文全角逗号，`" 分钟"` 前面有一个空格。

**2. `public boolean equals(Object o)`**：判断两张卡片是不是同一条行程。下面两行**已经写好**，不用改：

```java
if (!(o instanceof Trip)) {   // o 是 null，或者根本不是 Trip，就不相等
    return false;
}
Trip other = (Trip) o;        // 把 o 当成 Trip 来用，之后可以访问 other.from 等属性
```

你要接着写：当 `from` 的内容相同、`to` 的内容相同、`minutes` 也相同时返回 `true`，否则返回 `false`。
`minutes` 「相同」的意思是：两边都是 `null`，或者两边都不是 `null` 且值相等。

输入范围：`from`、`to` 不会是 `null`；`minutes` 是 `null` 或 1 到 600 之间的数。

## 示例

```java
Trip a = new Trip("东站", "机场", 35);
Trip b = new Trip("东站", "机场", 35);
Trip c = new Trip("机场", "东站", 35);
Trip d = new Trip("图书馆", "体育馆", null);
```

| 调用 | 返回 |
|---|---|
| `a.toString()` | `"东站 -> 机场，35 分钟"` |
| `"拼车：" + a` | `"拼车：东站 -> 机场，35 分钟"` |
| `d.toString()` | `"图书馆 -> 体育馆，时长未知"` |
| `a.equals(b)` | `true`（两张不同的卡片，内容相同） |
| `a.equals(c)` | `false`（起点终点反过来了） |
| `a.equals(d)` | `false` |
| `a.equals(null)` | `false` |

## 注意

- 测试里的字符串可能是运行时新建的，比较 `from`、`to` 要比内容，不能用 `==`。
- 时长可能大于 127（例如 150），两个 `Integer` 也要比较值，不能用 `==`。
- 一边的 `minutes` 是 `null`、另一边不是时，返回 `false`，不能抛出 NullPointerException（两个方向都会测试）。两边都是 `null` 算相同。
- `equals(null)` 以及和 `String` 等其他类型的对象比较，都返回 `false`（已经写好的两行会处理）。
- 不要修改 `Trip` 的属性和构造方法。
