## 提示 1

按课上讲的四步翻译：类名 → 属性 → 构造方法 → 其他方法。`-` 是 `private`，`+` 是 `public`，
UML 的 `名字 : 类型` 在 Java 里要反过来写成 `类型 名字`；方法后面没写返回类型就是 `void`。

## 提示 2

构造方法只有 `capacity` 一个参数，所以只给容量赋值；`amount` 是 `int` 属性，默认值就是 `0`。
`drink` 要处理「喝多了」的情况：减完之后如果小于 0，就改成 0。

## 提示 3

属性和 `drink` 的写法框架：

```text
private int capacity;
private int amount;

drink(ml)：
    amount 减去 ml
    如果 amount < 0，amount = 0
```
