## 提示 1

三个方法分别对应 `List` 的三个方法：`set`、按下标的 `remove(int index)`、按元素的 `remove(Object o)`。
关键是看清楚每个方法**返回什么**：很多时候返回值就是题目要的答案。

## 提示 2

- `set(i, e)` 返回的是被换掉的**旧**元素，不是新元素。
- `remove(int index)` 返回被删掉的元素；`remove(Object o)` 返回 `boolean`。
- `List<Integer>` 上写 `remove(number)`，因为 `number` 是 `int`，Java 会选按**下标**删的版本。
  要按号码删，得先把它变成 `Integer` 对象（上一章学过怎么做）。
- 叫号前先检查列表是不是空的。

## 提示 3

对照这两行（`xs` 是一个 `List<Integer>`，`k` 是一个 `int`）：

```java
xs.remove(k);                    // 删下标 k，返回被删的元素
xs.remove(Integer.valueOf(k));   // 删第一个等于 k 的元素，返回 boolean
```

退单用第二种，并把它的返回值直接交出去；叫号用第一种删下标 `0`，空列表先返回 `-1`。
