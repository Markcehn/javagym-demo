# 死胡同停车场

老城区有一条只有一个出入口的窄巷，车只能一辆接一辆往里停。想开走时，只有**最靠近巷口**的那辆（最后停进来的）能先出去，这就是一个栈。

物业想用数组来记录巷子里的车牌。请你写一个数组实现的栈 `AlleyParking`，属性已经声明好：

```java
class AlleyParking {
    private String[] cars;   // 存车牌的数组，下标 0 是巷子最里面（栈底）
    private int top;         // 栈顶（最靠近巷口那辆车）的下标，空栈时是 -1
    ...
}
```

## 任务

补全 `AlleyParking` 的构造方法和六个方法：

| 方法 | 做什么 |
|---|---|
| `AlleyParking(int initialCapacity)` | 新建一个长度为 `initialCapacity` 的数组，栈是空的（`top` 为 `-1`） |
| `public void push(String plate)` | 停进一辆车，放到栈顶。**数组满了**就先换一个**两倍长**的新数组，把旧的车牌按原顺序抄过去，再放新车 |
| `public String pop()` | 开走栈顶那辆车并返回车牌；**栈是空的就返回 `null`** |
| `public boolean isEmpty()` | 巷子里没有车时返回 `true` |
| `public int size()` | 巷子里现在有几辆车 |
| `public int capacity()` | 现在数组的长度（不是车的数量） |
| `public String toString()` | 从栈底到栈顶列出车牌，格式和 `List` 一样：`"[浙A01, 浙B02, 浙C03]"`；空栈是 `"[]"` |

输入范围：`initialCapacity` 在 1 到 100 之间；`plate` 不会是 `null`；测试最多 `push` 1000 次。

## 示例

```java
AlleyParking p = new AlleyParking(2);
p.push("浙A01");
p.push("浙B02");          // 数组正好满了，容量还是 2
p.push("浙C03");          // 放不下了：容量变成 4
```

| 接着调用 | 返回 |
|---|---|
| `p.size()` | `3` |
| `p.capacity()` | `4` |
| `p.toString()` | `"[浙A01, 浙B02, 浙C03]"` |
| `p.pop()` | `"浙C03"` |
| `p.toString()` | `"[浙A01, 浙B02]"` |
| `p.capacity()` | `4`（pop 不会缩小数组） |
| `p.pop()` | `"浙B02"` |
| `p.pop()` | `"浙A01"` |
| `p.pop()` | `null` |
| `p.isEmpty()` | `true` |

## 注意

- 只有在数组**已经放满**、还要再放一辆时才扩容；正好放满时不扩容。例如 `new AlleyParking(3)` 放 3 辆车后容量是 3，放第 4 辆时变成 6。
- 可以连续扩容多次：`new AlleyParking(1)` 放 5 辆车，容量依次变成 1、2、4、4、8。扩容后原来的车牌和顺序都不能丢。
- `pop` 不需要清空数组格子，也**不缩小**数组；但 `toString` 和 `size` 只能算 `0` 到 `top` 这一段，已经开走的车不能出现。
- 空栈上 `pop()` 返回 `null`，不能抛出异常；之后再 `push` 要正常工作。
- `toString` 中车牌之间是「英文逗号 + 空格」。
- 不要使用 `List`、`java.util.Stack` 或 `Arrays.copyOf`，自己用数组和循环完成。
