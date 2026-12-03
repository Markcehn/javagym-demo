# 校园寻宝线索

社团在校园里办寻宝游戏：每张线索卡上写着一个地点，并告诉你下一张卡藏在哪里。
整套线索就是一条单向链表，用 `Node` 类表示：

```java
class Node {
    String elem;   // 这张线索卡上的地点，不会是 null
    Node next;     // 下一张线索卡，最后一张是 null

    Node(String e) { ... }   // 已经写好
}
```

`Solution.java` 里已经写好了 `Node` 类。你只需要拿着第一张卡 `head`，顺着 `next` 往后走。

## 任务

**1. `public static int countClues(Node head)`**：返回这套线索一共有几张卡（节点个数）。

**2. `public static int findPosition(Node head, String place)`**：返回地点 `place` **第一次**出现在第几张卡上，
从 **1** 开始数；找不到时返回 **-1**。

输入范围：`head` 可能是 `null`（还没准备任何线索）；链表最多 100 个节点；`place` 不会是 `null`。

## 示例

链表：`图书馆 -> 食堂 -> 操场 -> 实验楼 -> null`

| 调用 | 返回 |
|---|---|
| `countClues(head)` | `4` |
| `findPosition(head, "图书馆")` | `1` |
| `findPosition(head, "操场")` | `3` |
| `findPosition(head, "宿舍")` | `-1` |
| `countClues(null)` | `0` |
| `findPosition(null, "食堂")` | `-1` |

## 注意

- `head` 是 `null` 时，`countClues` 返回 `0`，`findPosition` 返回 `-1`，不能抛出 NullPointerException。
- 最后一张卡也要算上、也要能找到（测试会找最后一个节点）。
- 同一个地点可能出现多次，返回**第一次**出现的位置。
- 地点要比较内容（测试里的字符串可能是运行时新建的），不能用 `==`。
- 只读链表，不要修改任何节点。
