## 提示 1

`SeedPacket q = p;` 只是多了一张写着同一地址的纸条（别名），袋子还是那一个。
想要第二个袋子，就必须再用一次 `new`。判断「是不是同一个对象」，本章讲过对引用用哪个运算符。

## 提示 2

`copyOf` 里：读出 `p.plant` 和 `p.seeds`，交给 `SeedPacket` 的构造方法，造出新对象再返回。
`isSamePacket` 不需要比较属性，也不需要专门处理 `null`：比较两个引用本身就够了，`null` 和 `null` 比较也不会出错。

## 提示 3

`copyOf` 的关键一行形如 `return new SeedPacket(…, …);`，括号里填原袋子的两个属性。
`isSamePacket` 只需要一行：返回 `a` 和 `b` 用比较地址的运算符比较的结果。
