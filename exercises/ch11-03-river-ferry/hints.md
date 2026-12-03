## 提示 1

`seats.length` 是容量（一共几个座位），`count` 是数量（坐了几个人），两者要分清。
上船时乘客坐到下标 `count` 的座位；查询时只看下标 `0` 到 `count - 1`，后面全是 `null`。

## 提示 2

`board` 里按顺序做三个检查，任何一个不通过就立刻 `return false`：先查 `null`（否则后面读 `p.weight` 会出错），再查是否满员，最后查载重。
载重检查可以直接调用自己的 `totalWeight()`，加上新乘客的体重后与 `maxLoad` 比较，注意「正好等于」是允许的。
两个查询方法的循环条件都用 `count`，不要用 `seats.length`。

## 提示 3

满员检查的关键一行：

```java
if (count >= seats.length) { return false; }
```
