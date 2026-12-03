# 公交卡充值与补卡

城市公交卡（`TransitCard`）只有一个属性：余额 `balance`（单位：元，整数）。
你要为售票窗口写三个小功能：乘车扣款、充值、补卡。

这道题的关键是记住：**对象当参数时，方法拿到的是地址的副本**。
方法可以通过它修改卡里的余额，调用者马上能看到；但方法里给形参重新 `new` 一张卡，换不掉调用者手里的变量。
所以补卡时，新卡必须用 `return` 交出去。

`TransitCard` 已经写在初始代码里（`public class Solution` 的后面），其中实例方法 `pay` 由你来完成：

```java
class TransitCard {
    int balance;
    TransitCard(int balance) { ... }
    boolean pay(int fare) { ... }   // 由你实现
}
```

## 任务

1. 实例方法 `boolean pay(int fare)`（在 `TransitCard` 里）：余额 **大于或等于** `fare` 时，从余额中扣掉 `fare`，返回 `true`；
   否则余额不变，返回 `false`。`fare` 范围 0 到 100。
2. `public static int topUp(TransitCard card, int amount)`（在 `Solution` 里）：给 `card` 这张卡充值 `amount` 元，
   返回充值后的余额。`amount` 范围 0 到 1000。如果 `card` 是 `null`，什么也不做，返回 `-1`。
3. `public static TransitCard replace(TransitCard old)`（在 `Solution` 里）：补卡。返回一张**新的**卡，余额等于旧卡的余额；
   同时把旧卡的余额改成 `0`（旧卡作废）。如果 `old` 是 `null`，返回一张余额为 `0` 的新卡。

余额范围 0 到 100000。

## 示例

| 操作 | 结果 |
|---|---|
| `c = new TransitCard(10)`，然后 `c.pay(3)` | 返回 `true`，`c.balance` 变成 `7` |
| `c = new TransitCard(2)`，然后 `c.pay(3)` | 返回 `false`，`c.balance` 仍是 `2` |
| `c = new TransitCard(20)`，然后 `topUp(c, 50)` | 返回 `70`，`c.balance` 也变成 `70` |
| `topUp(null, 50)` | `-1` |
| `c = new TransitCard(35)`，然后 `n = replace(c)` | `n` 是新卡，`n.balance` 是 `35`，`c.balance` 变成 `0` |

## 注意

- 余额正好等于 `fare` 时可以支付，支付后余额为 `0`；`fare` 为 `0` 时总能支付。
- 测试会用别名检查：`TransitCard alias = c;` 之后对 `alias` 充值或扣款，`c.balance` 也要跟着变。
- 测试会检查 `replace` 返回的卡不是旧卡本身（`return old;` 不行）。
- `topUp(null, …)` 和 `replace(null)` 都不能抛出异常。
