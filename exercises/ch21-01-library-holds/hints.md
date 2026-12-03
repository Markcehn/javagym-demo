## 提示 1

用讲解第 2 节的办法：`list` 的**末尾**当队尾，**下标 0** 当队头。
每个方法都只需要调用一两个 `List` 的方法（第 17 章学过的 `add`、`get`、`remove`、`size`、`isEmpty`）。

## 提示 2

- `enqueue`：加到末尾。
- `dequeue` 和 `peek` 的区别只在于「取走」还是「只看」：一个用 `remove(0)`，一个用 `get(0)`。
- 这两个方法都要**先判断队列是否为空**，空的时候直接返回 `null`；否则空 List 上调用 `remove(0)` / `get(0)` 会抛异常。

## 提示 3

`dequeue` 的结构：

```java
if (list.isEmpty()) {
    return null;
}
return list.remove(0);
```

`peek` 照着写，只把最后一行换成「读出下标 0 但不删除」。`isEmpty` 和 `size` 各一行，直接返回 `list` 对应方法的结果。
