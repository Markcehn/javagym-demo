## 提示 1

两个方法都要「顺着 `next` 把链表走一遍」，用讲解第 2 节的 `while` 遍历模板。
`head` 是 `null` 时循环一次也不执行，正好对应空链表。

## 提示 2

- 用新变量 `cur` 往后走，每一轮最后都要让 `cur` 指向下一个节点，否则会死循环。
- 循环条件用 `cur != null`，而不是 `cur.next != null`，否则最后一张卡会被漏掉。
- `findPosition` 需要再用一个 `int` 变量记位置，从 1 开始，每走一步加 1；找到就直接 `return`。

## 提示 3

`findPosition` 的循环体大致是：

```java
if (cur.elem.equals(place)) {
    return position;
}
position++;
cur = cur.next;
```

循环外面还差最后一句：走完都没找到时返回什么？
