# 小渡船上船检查

河边有一条小渡船（`Ferry`）。船上的座位数是固定的（容量），船还有一个**最大载重** `maxLoad`（单位：千克）。
船夫在岸边挨个检查乘客（`Passenger`，每人有体重 `weight`），决定让不让他上船。

`Ferry` 用一个对象数组 `seats` 存乘客，再用 `count` 记录**已经上船几个人**。
座位从下标 `0` 开始依次坐：已上船的乘客在 `seats[0]` 到 `seats[count - 1]`，后面的座位都是 `null`。

`Passenger` 类、`Ferry` 的字段和构造方法已经写在初始代码里（`public class Solution` 的后面）：

```java
class Passenger {
    int weight;
    Passenger(int weight) { ... }
}

class Ferry {
    Passenger[] seats;   // 长度 = 座位数（容量）
    int count;           // 已上船人数，一开始是 0
    int maxLoad;         // 最大载重
    Ferry(int capacity, int maxLoad) { ... }
}
```

## 任务

在 `Ferry` 里实现三个实例方法：

1. `boolean board(Passenger p)`：乘客 `p` 申请上船。以下任一情况**拒绝**，返回 `false`，船上一切不变：
   - `p` 是 `null`；
   - 座位已满（已上船人数等于座位数）；
   - 让他上船后，船上总体重会**超过** `maxLoad`（正好等于 `maxLoad` 是可以的）。

   否则让他坐进下一个空座位（就是下标 `count` 的座位），人数加一，返回 `true`。
2. `int totalWeight()`：返回已上船乘客的体重总和。
3. `int heaviestWeight()`：返回已上船乘客中最大的体重；船上没人时返回 `0`。

参数范围：座位数 0 到 30，`maxLoad` 0 到 5000，每位乘客体重 1 到 200。

## 示例

| 操作（按顺序） | 结果 |
|---|---|
| `f = new Ferry(3, 500)` | 空船，`f.count` 是 `0` |
| `f.board(new Passenger(60))` | `true` |
| `f.board(new Passenger(80))` | `true` |
| `f.board(new Passenger(70))` | `true` |
| `f.board(new Passenger(50))` | `false`（座位满了） |
| `f.totalWeight()` | `210` |
| `f.heaviestWeight()` | `80` |

再看载重：`g = new Ferry(5, 150)`，体重 `70`、`80` 的两人都能上船（总重正好 150），
接着体重 `1` 的乘客会被拒绝，因为总重会变成 151。

## 注意

- 被拒绝的乘客不影响后面的人：一个太重的人被拒绝后，更轻的人仍然可以上船。
- 船没坐满时，`seats` 后面的格子是 `null`。两个查询方法只能看已上船的乘客，碰到 `null` 会抛出 NullPointerException。
- 座位数为 `0` 的船谁也上不去；空船的 `totalWeight()` 和 `heaviestWeight()` 都返回 `0`。
- 测试会检查乘客对象确实放进了 `seats` 中正确的位置。
