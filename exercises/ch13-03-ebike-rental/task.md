# 租一辆电量最足的电动车

城市共享电动车的后台把所有车放在一个 `EBike[]` 里。每辆车有编号 `code`、所在站点 `station`、
剩余电量 `battery`（0 到 100）和是否已被别人预订 `reserved`。数组中有些位置是 `null`，表示这个车位的车已经下线。

```java
class EBike {
    String code;
    String station;
    int battery;
    boolean reserved;
    ...
}
```

用户在某个站点打开 App，系统要推荐一辆**就在这个站点**、**没有被预订**的车里**电量最高**的那辆。

## 任务

实现方法 `public static EBike pickBike(EBike[] bikes, String station)`：
在所有同时满足下面两个条件的车里，返回 `battery` 最大的那辆车（返回数组里的那个对象本身）：

1. 车不是 `null`，并且 `station` 与参数 `station` 的内容相同；
2. `reserved` 是 `false`。

没有任何一辆车满足条件时，返回 `null`。

输入范围：`bikes` 不会是 `null`，长度在 0 到 50 之间，元素可能是 `null`；非 `null` 的车的 `code`、`station` 都不是 `null`；
参数 `station` 不是 `null`。

## 示例

```java
EBike[] bikes = {
    new EBike("E-11", "东门", 90, true),
    null,
    new EBike("E-12", "南湖", 95, false),
    new EBike("E-13", "东门", 40, false),
    new EBike("E-14", "东门", 75, false)
};
```

| 调用 | 返回 |
|---|---|
| `pickBike(bikes, "东门")` | 编号为 `"E-14"` 的那辆 |
| `pickBike(bikes, "南湖")` | 编号为 `"E-12"` 的那辆 |
| `pickBike(bikes, "西苑")` | `null` |

`E-11` 电量最高但已被预订，`E-12` 不在东门，所以东门的推荐是 `E-14`。

## 注意

- 站点名是运行时得到的字符串，比较内容不能用 `==`。
- 数组的第一个元素可能是 `null`，也可能不合格，所以不能直接拿它当「目前最好」的起点。
- 合格的车可能在第一个或最后一个位置。
- 多辆合格的车电量相同时，返回数组中**最靠前**的那辆。
- 合格的车电量可能是 `0`，它仍然算合格，应该被返回。
- `bikes` 是空数组、全是 `null` 或没有合格的车时，返回 `null`。
- `EBike` 类已经写在 `Solution.java` 里，不要修改它。
