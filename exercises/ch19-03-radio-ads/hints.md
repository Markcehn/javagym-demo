## 提示 1

讲解第 4 节的删除只能删「`cur` **后面**」的节点。开头的节点前面没有节点，所以要**分两段**处理：
先处理开头（移动 `head`），再用 `cur` 处理后面的部分。最后返回 `head`。

## 提示 2

- 开头：用一个 `while`，只要 `head` 不是 `null` 而且是广告，就让 `head` 指向下一个。连续几条都会被这样去掉。
- 后面：让 `cur` 停在一个**保留下来的**节点上，每次检查 `cur.next`。
- 如果 `cur.next` 是广告，就跳过它，但这时 `cur` **不要动**——新的 `cur.next` 也可能是广告。
  只有 `cur.next` 不是广告时，`cur` 才往后走。循环条件是 `cur.next != null`。

## 提示 3

第二段的循环体大致是：

```java
if (cur.next.elem.equals(ad)) {
    cur.next = cur.next.next;
} else {
    // 还差一句：cur 往后走
}
```

别忘了第一段结束后 `head` 可能已经是 `null`，这时不能再让 `cur` 从它开始读 `cur.next`。
