## 提示 1

用一个下标 `i` 同时访问 `ledger[i]` 和 `counted[i]`。比较之前先处理 `null`，
比较两个 `Integer` 的值要用讲解里说的 `equals`。

## 提示 2

- 有一边是 `null`，这一格就直接跳过（可以用 `continue`）；这样也顺便排除了「两边都是 `null`」。
- 确认都不是 `null` 以后，才能调用 `ledger[i].equals(...)`，否则对 `null` 调用方法会抛出 NullPointerException。
- `==` 在 -128 到 127 之间碰巧能用，所以小数字的测试会通过、大数字的测试会失败，别被骗了。

## 提示 3

循环体可以这样开头：

```java
if (ledger[i] == null || counted[i] == null) {
    continue;
}
```

接下来再用 `equals` 比较这两个值，相同就计数加一。
