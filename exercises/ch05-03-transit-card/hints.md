## 提示 1

`pay` 是实例方法，直接读写这张卡自己的 `balance`（也可以写成 `this.balance`）。
`topUp` 和 `replace` 的参数是卡的「地址副本」：通过它改余额，调用者能看到；但给参数赋一张新卡，调用者看不到。

## 提示 2

`pay`：用 `if` 判断余额是否 `>=` 车费，够才扣，并分别返回 `true` / `false`。
`topUp`：先处理 `card == null` 的情况，再修改 `card.balance`。
`replace`：先处理 `null`；新卡的余额要在把旧卡清零**之前**读出来，否则新卡拿到的就是 0。

## 提示 3

`topUp` 的关键一行形如 `card.balance += amount;`，然后返回 `card.balance`。
`replace` 的思路（伪代码）：新卡 = new TransitCard(旧卡余额)；旧卡余额 = 0；返回新卡。
