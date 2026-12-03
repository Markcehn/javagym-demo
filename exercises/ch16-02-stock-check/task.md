# 文具店盘点

文具店每个月底盘点一次。货架上的每一格放一种文具，电脑账本里记着每一格**应该有**多少件，
店员再一格一格**实际点数**。两份数据都存成 `Integer[]`，同一个下标表示同一个格子：

- `ledger[i]`：账本上第 `i` 格的数量，`null` 表示账本里没有这一格的记录；
- `counted[i]`：实际点到的第 `i` 格的数量，`null` 表示这一格还没来得及点。

店长想知道：有多少个格子**两边都有数字，而且数字相同**。

## 任务

实现方法 `public static int countMatches(Integer[] ledger, Integer[] counted)`：
返回满足「`ledger[i]` 和 `counted[i]` 都不是 `null`，并且两者的值相等」的下标 `i` 的个数。

输入范围：两个数组都不会是 `null`，长度相同，在 0 到 100 之间；元素可能是 `null`，不是 `null` 的元素在 0 到 10000 之间。

## 示例

| 调用 | 返回 |
|---|---|
| `countMatches(new Integer[]{12, 5, null, 40}, new Integer[]{12, 6, 3, 40})` | `2` |
| `countMatches(new Integer[]{200, 1500}, new Integer[]{200, 1500})` | `2` |
| `countMatches(new Integer[]{null, 8}, new Integer[]{null, 9})` | `0` |
| `countMatches(new Integer[]{}, new Integer[]{})` | `0` |

第一个例子：第 0 格（12 和 12）、第 3 格（40 和 40）一致；第 1 格数量不同；第 2 格账本是 `null`，不算。

## 注意

- 数量可能大于 127（例如 200、1500）。两个 `Integer` 用 `==` 比较的是**是不是同一个对象**，大数字会得到错误的 `false`，要比较值。
- 只要有一边是 `null` 就不算一致；**两边都是 `null` 也不算**。
- 不能对 `null` 调用方法，也不能把 `null` 拆箱，否则会抛出 NullPointerException。
- 数量为 `0` 是正常的数字，两边都是 `0` 算一致。
