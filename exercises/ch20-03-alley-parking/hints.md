## 提示 1

照着讲解第 4 节的 `ArrayStack` 来写：一个数组加一个整数 `top`。空栈时 `top` 是 `-1`，所以车的数量是 `top + 1`，判空看 `top` 是不是小于 0。容量就是数组的 `.length`。

## 提示 2

- `push`：先判断「下一个位置」是否已经超出数组（`top + 1` 等于数组长度）。超出了就新建一个长度是 `2 * cars.length` 的数组，用 `for` 循环把下标 `0` 到 `top` 的车牌抄过去，再让 `cars` 指向新数组。然后 `top` 加 1，把车牌放进去。
- `pop`：空栈返回 `null`；否则先取 `cars[top]` 再让 `top` 减 1，注意是 `top--` 不是 `--top`。
- `toString`：只循环 `0` 到 `top`，第一个车牌前面不加逗号。

## 提示 3

```java
public void push(String plate) {
    if (top + 1 == cars.length) {
        String[] bigger = new String[2 * cars.length];
        // 用 for 循环把 cars[0] 到 cars[top] 抄进 bigger
        cars = bigger;
    }
    top++;
    cars[top] = plate;
}
```

`toString` 可以从 `"["` 开始拼接，下标 `i > 0` 时先拼 `", "` 再拼 `cars[i]`，最后拼 `"]"`。
