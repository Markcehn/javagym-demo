# 热门书预约排队

学校图书馆有一本很抢手的新书，只有一本。想借的同学先在系统里**预约**，书还回来时，系统通知**最早预约**的那位同学来取。
这正是一个队列：先预约的先借到。

你要写一个用 `List` 实现的预约队列类 `HoldQueue`。`Solution.java` 里已经写好了类的外壳和存放名字的属性：

```java
class HoldQueue {
    private List<String> list = new ArrayList<>();   // 下标 0 是队头，末尾是队尾
    ...
}
```

## 任务

在 `HoldQueue` 里实现下面五个方法：

| 方法 | 作用 |
|---|---|
| `void enqueue(String reader)` | 同学 `reader` 预约，排到**队尾** |
| `String dequeue()` | 书还回来了：取走并返回**队头**的名字；队列为空时返回 `null` |
| `String peek()` | 只**看一眼**队头是谁，不取走；队列为空时返回 `null` |
| `boolean isEmpty()` | 队列里没有人时返回 `true` |
| `int size()` | 队列里现在有几个人 |

`toString()` 已经写好（返回 `list.toString()`，例如 `"[小周, 阿敏]"`），不要修改；`list` 属性也不要改。

输入范围：`reader` 不会是 `null`，同一个名字可能预约多次（每次都算一个人）；一次测试最多 100 次操作。

## 示例

```java
HoldQueue q = new HoldQueue();
q.enqueue("小周");
q.enqueue("阿敏");
q.enqueue("大卫");
```

| 接着调用 | 返回 | 之后的队列 |
|---|---|---|
| `q.size()` | `3` | `[小周, 阿敏, 大卫]` |
| `q.peek()` | `"小周"` | `[小周, 阿敏, 大卫]`（没变） |
| `q.dequeue()` | `"小周"` | `[阿敏, 大卫]` |
| `q.dequeue()` | `"阿敏"` | `[大卫]` |
| `q.isEmpty()` | `false` | `[大卫]` |
| `q.dequeue()` | `"大卫"` | `[]` |
| `q.dequeue()` | `null` | `[]` |
| `q.peek()` | `null` | `[]` |
| `q.isEmpty()` | `true` | `[]` |

## 注意

- 队列为空时 `dequeue()` 和 `peek()` 都要返回 `null`，**不能抛出异常**（`remove(0)` 和 `get(0)` 在空 List 上会抛 `IndexOutOfBoundsException`，要先判断）。
- `peek()` 不能改变队列：调用多少次，`size()` 和之后 `dequeue()` 的结果都不变。
- 队列空了以后还可以继续 `enqueue`，照常使用。
- 不要用 `removeFirst()`、`getFirst()`：它们是 Java 21 才有的方法，这里用 Java 17 编译。
