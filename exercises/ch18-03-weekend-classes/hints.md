## 提示 1

「周日来过没有」是一个「有没有」的问题：先把 `sunday` 的学号逐个 `add` 进一个 `Set<Integer>`，之后用 `contains` 查询。
结果也用集合装，同一个学号签几次都只会留下一个。

## 提示 2

`bothDays` 和 `onlySaturday` 的写法几乎一样：都是走遍 `saturday`，区别只在于 `contains` 的结果是 `true` 还是 `false` 时才放进结果。
`exactlyOneDay` 要按从小到大打印，`HashSet` 做不到，换成讲解里那种会自动排序的 Set。
「只来周日的」不用重写：把两个参数交换位置传给 `onlySaturday` 就行。

## 提示 3

`exactlyOneDay` 的骨架大致是：

```java
Set<Integer> result = new TreeSet<>();
for (int id : onlySaturday(saturday, sunday)) {
    // 放进 result
}
// 再用 onlySaturday(sunday, saturday) 做一遍同样的事
```
