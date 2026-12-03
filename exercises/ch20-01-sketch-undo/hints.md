## 提示 1

每个方法都交给类里的 `strokes` 列表去做（讲解第 3 节的「组合」）。栈顶就是列表的**末尾**，所以放进去用 `List` 的添加方法，拿出来和查看都看最后一个下标。

## 提示 2

- 最后一个元素的下标是 `strokes.size() - 1`，不是 `strokes.size()`（会越界），也不是 `0`（那是栈底）。
- `pop` 和 `peek` 都要**先**判断列表是不是空的，空就直接返回 `null`。
- `pop` 用 `remove(下标)`，它会删掉并返回那个元素；`peek` 用 `get(下标)`，只读不删。

## 提示 3

```java
public String pop() {
    if (strokes.isEmpty()) {
        return null;
    }
    return strokes.remove(strokes.size() - 1);
}
```

`peek` 和它几乎一样，只是把删除换成读取；`isEmpty` 和 `size` 各一行，直接用列表的同名方法。
