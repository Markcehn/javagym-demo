# 宠物寄养登记

假期里，一家宠物寄养店用程序登记每个笼位住着谁。笼位（`Kennel`）有一个属性 `guest`，指向住在里面的宠物（`Pet`）；
没有宠物入住时，`guest` 就是 `null`（引用类型属性的默认值）。有的宠物刚被捡来，还没起名字，`name` 也是 `null`。

前台查询时，程序**绝不能**因为碰到 `null` 而抛出空指针异常（NullPointerException）。

两个类已经写在初始代码里（`public class Solution` 的后面）：

```java
class Pet {
    String name;   // 名字，可能是 null
    int age;       // 年龄（岁）
    Pet(String name, int age) { ... }
}

class Kennel {
    Pet guest;     // 入住的宠物，没有时为 null
}
```

## 任务

在 `Solution` 里实现两个方法：

1. `public static String guestName(Kennel k)`：返回笼位里宠物的名字，按下面的顺序判断：
   - `k` 是 `null`（没有这个笼位）：返回 `"没有这个笼位"`
   - 笼位存在，但 `guest` 是 `null`：返回 `"空笼位"`
   - 有宠物，但名字是 `null`：返回 `"无名宠物"`
   - 否则返回宠物的名字
2. `public static int totalAge(Pet a, Pet b)`：返回两只宠物的年龄之和。某个参数是 `null` 时，它按 `0` 岁计算。
   年龄范围 0 到 30。

## 示例

| 调用 | 返回 |
|---|---|
| `guestName(k)`，`k.guest` 是 `new Pet("豆包", 3)` | `"豆包"` |
| `guestName(new Kennel())` | `"空笼位"` |
| `guestName(null)` | `"没有这个笼位"` |
| `totalAge(new Pet("豆包", 3), new Pet("可乐", 5))` | `8` |
| `totalAge(new Pet("豆包", 3), null)` | `3` |

## 注意

- 名字是空字符串 `""` 不算 `null`，原样返回 `""`。
- `totalAge(null, null)` 返回 `0`。
- 测试会传入 `null`，任何情况下都不能抛出异常。
