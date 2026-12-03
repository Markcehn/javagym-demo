## 提示 1

对 `null` 访问属性（比如 `k.guest`）会在运行时抛出 NullPointerException。
所以每次用 `.` 之前，先用 `if` 和 `== null` / `!= null` 确认这个引用确实指向一个对象。

## 提示 2

`guestName` 要**从外往里**检查：先查 `k`，再查 `k.guest`，最后查 `k.guest.name`。
顺序不能反：如果 `k` 是 `null`，连 `k.guest` 都不能写。每查出一个 `null` 就立刻 `return` 对应的文字（早返回）。
`totalAge` 里两个参数互不影响，分别判断即可。

## 提示 3

`guestName` 的结构是三个 `if` 依次排列，例如第一个是 `if (k == null) { return "没有这个笼位"; }`，
后面两个照着写，最后一行返回名字。
`totalAge` 先写 `int total = 0;`，然后 `if (a != null)` 时把 `a.age` 加到 `total` 上，`b` 同理。
