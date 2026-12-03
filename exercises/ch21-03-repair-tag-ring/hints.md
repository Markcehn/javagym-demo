## 提示 1

照着讲解第 3、4 节的规则写：两个下标 `first`、`last` 记队头和队尾，元素在数组里**不挪动**。
空队列只认 `first == -1`。「往后走一格」一律写成 `(下标 + 1) % array.length`，`enqueue`、`dequeue`、`toString` 三处都要用。

## 提示 2

- `enqueue`：先分「空队列」和「非空」两种情况调整下标；非空时 `last` 走一格后，和 `first` 比较，相等就是满了要扩容；不管哪种情况，最后都是 `array[last] = tag;`。
- 扩容：新数组长度是两倍；循环 `i` 从 `0` 到旧长度 `- 1`，从 `first` 开始取旧元素。`last` 要设成**旧长度**，所以必须在 `array = newArray;` 之前赋值。
- `dequeue`：先记下 `array[first]`，再判断 `first == last`（唯一元素）还是要让 `first` 往后走。
- `toString`：从 `first` 出发，用 `while (i != last)` 一格格往后走，最后补上 `"]"`。

## 提示 3

扩容那一段的关键几行：

```java
String[] newArray = new String[array.length * 2];
for (int i = 0; i < array.length; i++) {
    newArray[i] = array[(first + i) % array.length];
}
// 还差三句：first 设为 0，last 设为旧长度，再让 array 指向 newArray（注意顺序）
```

`dequeue` 里非唯一元素时：`first = (first + 1) % array.length;`
