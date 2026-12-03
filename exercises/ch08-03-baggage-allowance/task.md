# 航班托运行李额度

一家航空公司按**舱位代码**规定免费托运行李的重量（公斤）：

| 舱位代码 | 免费额度 |
|---|---|
| `"basic"` | 0 |
| `"saver"`、`"economy"` | 23 |
| `"premium"` | 28 |
| `"business"`、`"first"` | 32 |

另外，常旅客会员（`member` 为 `true`）在上面的额度上**再加 10 公斤**。

## 任务

实现方法 `public static int baggageAllowance(String fareClass, boolean member)`，返回这位乘客的免费托运额度（公斤）：

- `fareClass` 是上表中的代码时，返回对应额度；如果 `member` 为 `true`，再加 10。
  例如 `"basic"` 的会员是 0 + 10 = 10。
- `fareClass` 不是上表中的任何一个代码时，返回 `-1`，**不管是不是会员**。
- 代码**区分大小写**：只认全小写，`"Economy"`、`"FIRST"` 都算不认识的代码。
- `fareClass` 不会是 `null`，但可能是空字符串 `""`（也是不认识的代码）。

请用**箭头写法的 switch 表达式**（`int x = switch (…) { case … -> …; default -> …; };`）求出基础额度，
同一额度的几个代码写在同一个 `case` 里，用逗号隔开。

## 示例

| 调用 | 返回 |
|---|---|
| `baggageAllowance("economy", false)` | `23` |
| `baggageAllowance("premium", true)` | `38` |
| `baggageAllowance("basic", true)` | `10` |
| `baggageAllowance("Economy", false)` | `-1` |
| `baggageAllowance("cargo", true)` | `-1` |

## 注意

- 测试会检查表中的每一个代码（会员和非会员都有）、大小写不同的代码、空字符串和其他不认识的代码。
- 不认识的代码即使是会员也返回 `-1`，不能变成 `9`。
