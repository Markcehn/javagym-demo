## 提示 1

两个方法都是在重写 `Object` 的方法，所以名字、参数、返回类型要和题目写的一模一样。
`toString` 用字符串拼接；`equals` 里字符串和 `Integer` 都要用 `equals` 比较内容。

## 提示 2

- `toString`：先用 `if` 判断 `minutes == null`，两种情况分别拼字符串。拼接时 `minutes` 会自动变成文字。
- `equals`：先比较 `from` 和 `to`，有一个不同就返回 `false`。
- 时长分三种情况：两边都是 `null`（相同）；只有一边是 `null`（不同）；都不是 `null`（比较值）。
  在确认 `minutes` 不是 `null` 之前，不能调用 `minutes.equals(...)`。

## 提示 3

时长部分可以这样处理（`Objects.equals(a, b)` 也能做到同样的事，见字符串那一章）：

```java
if (minutes == null || other.minutes == null) {
    return minutes == null && other.minutes == null;
}
```

最后剩下「两边都不是 `null`」的情况，用 `equals` 比较值并返回结果。
