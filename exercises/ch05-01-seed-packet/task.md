# 分装种子袋

社区花园有一个种子柜，每个种子袋上写着植物名和里面的种子数。
志愿者小林想把一袋种子「照样分装」出一袋给邻居：新袋子和原来的写着一样的植物名、一样的种子数，
但它必须是**另一个袋子**。邻居从自己那袋里拿走种子，柜子里的原袋不能跟着变少。

种子袋用下面这个类表示（已经写在初始代码里，`Solution.java` 中 `public class Solution` 的后面）：

```java
class SeedPacket {
    String plant;   // 植物名
    int seeds;      // 种子数
    SeedPacket(String plant, int seeds) { ... }
}
```

## 任务

在 `Solution` 里实现两个方法：

1. `public static SeedPacket copyOf(SeedPacket p)`：返回一个**新的** `SeedPacket` 对象，
   它的 `plant` 和 `seeds` 与 `p` 相同。之后修改新袋子的属性，`p` 不受影响（反过来也一样）。
   `p` 不会是 `null`；`seeds` 范围 0 到 100000，`plant` 可能是空字符串 `""`。
2. `public static boolean isSamePacket(SeedPacket a, SeedPacket b)`：`a` 和 `b` 指向**同一个**种子袋时返回 `true`，
   否则返回 `false`。内容一样但是两个不同的袋子，也算 `false`。`a`、`b` 可能是 `null`。

## 示例

| 调用 | 返回 |
|---|---|
| `copyOf(p)`，其中 `p` 是 `new SeedPacket("向日葵", 40)` | 一个新的种子袋，植物名 `"向日葵"`，种子数 `40`，且不是 `p` 本身 |
| `isSamePacket(p, q)`，其中 `q = p` | `true` |
| `isSamePacket(p, copyOf(p))` | `false` |

## 注意

- 测试会检查 `copyOf` 返回的对象**不是**原来那个对象（直接 `return p;` 不行）。
- `isSamePacket(null, null)` 返回 `true`（两个都不指向任何袋子）；一个是 `null`、另一个不是，返回 `false`。
