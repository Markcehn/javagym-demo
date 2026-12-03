# 奶茶店的集章卡

街角的奶茶店发集章卡：每买 **1 杯**盖 **1 个章**，集满 **10 个章**可以换 **1 杯免费**奶茶。
换的时候，每换一杯就用掉 10 个章，凑不满 10 个的零头章留在卡上，下次接着攒。

请写出集章卡的类 `StampCard`。它写在 `Solution.java` 里 `public class Solution` 的后面，写成不带 `public` 的 `class StampCard`。

## 任务

在类 `StampCard` 中，自己声明需要的 `private` 属性（至少要记住：持卡人、卡上现有章数、一共换过几杯），然后实现：

1. 构造方法 `StampCard(String owner, int stamps)`：持卡人是 `owner`，卡上一开始有 `stamps` 个章（老顾客转卡时可能不是 0），换过的杯数从 0 开始。
2. `public String getOwner()`：返回持卡人。
3. `public int getStamps()`：返回卡上**现有**章数。
4. `public void buy(int cups)`：买了 `cups` 杯，每杯盖一个章。
5. `public int freeCups()`：返回**现在**能换几杯免费奶茶（只查询，不改变卡上的章）。
6. `public void redeemAll()`：把现在能换的免费奶茶全部换掉：卡上只留下零头章，换过的杯数相应增加。
7. `public int getRedeemed()`：返回这张卡**一共**换过几杯免费奶茶。

参数范围：`owner` 不为空；`stamps` 在 0 到 1000 之间；`cups` 在 0 到 100 之间。

## 示例

```java
StampCard card = new StampCard("小雨", 3);
card.buy(8);          // 现在有 11 个章
card.freeCups();      // 1
card.redeemAll();
card.getStamps();     // 1（用掉 10 个，剩 1 个零头）
card.getRedeemed();   // 1
```

## 注意

- 章数不到 10 时 `freeCups()` 返回 `0`，此时 `redeemAll()` 什么也不改变。
- 章数正好是 10 的倍数时，换完后卡上剩 `0` 个章。
- `buy(0)` 不改变章数。
- 测试会同时使用**好几张卡**，每张卡的章数和换过的杯数必须各算各的。
- 提示：本章还没学 `if`，这道题也不需要它，整数除法 `/` 和取余 `%` 就够了。
