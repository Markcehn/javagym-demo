## 提示 1

这是数组里的线性查找：逐个查看挂钩，找到就返回下标，全部看完都没找到返回 -1。
比较名字用字符串的 `equalsIgnoreCase` 方法，它比较内容并且不区分大小写。

## 提示 2

两个地方可能是 `null`：数组里的空挂钩和参数 `guest`。在 `null` 上调用方法会抛出 `NullPointerException`，
所以先单独处理 `guest == null`，循环里先判断 `hooks[i] != null` 再比较。
`==` 比较的是引用（是不是同一个对象），不是内容，这里不能用。

## 提示 3

循环里的关键判断（利用 `&&` 的短路：左边为 `false` 时右边不会执行）：

```java
if (hooks[i] != null && hooks[i].equalsIgnoreCase(guest)) {
```
