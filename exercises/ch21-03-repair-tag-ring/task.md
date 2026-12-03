# 修车铺的环形挂钩架

街角的自行车修理铺把待修车的取件牌挂在一排挂钩上。师傅总是先修**最早挂上**的那辆，修完就把牌子摘下来；
新来的车挂到最后一张牌后面的空钩上，挂到最右边以后**绕回最左边**的空钩接着挂。挂钩全满了，就换一排**两倍长**的新架子。

这就是讲解第 3、4 节的环形数组队列。`Solution.java` 里已经写好了 `RepairRack` 类的属性、构造方法和几个查看状态的方法：

```java
class RepairRack {
    private String[] array;   // 挂钩，长度就是容量
    private int first = -1;   // 队头（最早的牌子）在哪个下标，空队列时是 -1
    private int last = -1;    // 队尾（最新的牌子）在哪个下标，空队列时是 -1

    RepairRack(int capacity) { array = new String[capacity]; }

    int firstIndex() { return first; }       // 已写好
    int lastIndex() { return last; }         // 已写好
    int capacity() { return array.length; }  // 已写好
    boolean isEmpty() { return first == -1; } // 已写好
}
```

## 任务

在 `RepairRack` 里实现三个方法：

**1. `void enqueue(String tag)`**：挂上一张新牌子。

- 空队列时：`first` 和 `last` 都设为 `0`；
- 否则：`last` 往后走一格 `(last + 1) % array.length`；如果这时 `last` **追上了** `first`（数组满了），
  就换一个**两倍长**的新数组，从 `first` 开始按队列顺序复制旧元素（`newArray[i] = array[(first + i) % array.length]`），
  然后 `first = 0`，`last = 旧长度`；
- 最后把 `tag` 放进 `array[last]`。

**2. `String dequeue()`**：摘下并返回队头的牌子。

- 空队列时返回 `null`；
- 取出 `array[first]`；如果它是唯一的元素（`first == last`），`first` 和 `last` 都变回 `-1`；
  否则 `first` 往后走一格（同样要 `% array.length`）。

**3. `public String toString()`**：从队头到队尾列出牌子，格式和 `List` 一样，例如 `"[C, D, E]"`；空队列返回 `"[]"`。
元素之间是「逗号 + 空格」。

输入范围：`capacity` 在 1 到 10 之间；`tag` 不会是 `null`；一次测试最多 100 次操作。

## 示例

`new RepairRack(3)` 之后（`_` 表示从没挂过东西的钩子）：

| 操作 | 返回 | `first` | `last` | `capacity()` | 数组 | `toString()` |
|---|---|---|---|---|---|---|
| 开始 | | -1 | -1 | 3 | `_ _ _` | `[]` |
| `enqueue("A")` | | 0 | 0 | 3 | `A _ _` | `[A]` |
| `enqueue("B")` | | 0 | 1 | 3 | `A B _` | `[A, B]` |
| `enqueue("C")` | | 0 | 2 | 3 | `A B C` | `[A, B, C]` |
| `dequeue()` | `"A"` | 1 | 2 | 3 | `A B C` | `[B, C]` |
| `enqueue("D")` | | 1 | **0** | 3 | `D B C` | `[B, C, D]` |
| `enqueue("E")` | | **0** | **3** | **6** | `B C D E _ _` | `[B, C, D, E]` |
| `dequeue()` | `"B"` | 1 | 3 | 6 | `B C D E _ _` | `[C, D, E]` |

倒数第二行：`last = (0 + 1) % 3 = 1`，追上了 `first`（1），数组满了。从 `first = 1` 开始复制 B、C、D，
`first = 0`，`last = 3`（旧长度），再把 E 放进下标 3。

## 注意

测试会在每一步之后检查 `firstIndex()`、`lastIndex()`、`capacity()` 和 `toString()`，所以要严格按上面的规则移动下标：

- 空队列时 `dequeue()` 返回 `null`，下标保持 `-1`。
- 只剩一个元素时 `first == last`，这**不是**空队列；把它取走后两者都变回 `-1`，下一次 `enqueue` 又从下标 `0` 开始。
- `last < first` 是正常的绕圈状态；`first` 绕过数组末尾时也要回到 `0`。
- **满了的时候 `first` 不一定是 0**：扩容时一定要从 `first` 开始复制，不能照着下标 `array[i]` 抄。
- 容量为 1 时，第二次 `enqueue` 就会扩容。
- 只有 `last` 追上 `first` 时才扩容，没满不要提前扩容。
- 不要使用 `java.util.Queue`、`ArrayDeque` 或 `List`，用数组和两个下标完成。
