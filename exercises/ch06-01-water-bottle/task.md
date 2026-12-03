# 照着类图写水壶

阿杰在做一个「喝水提醒」小程序，队友已经画好了水壶类的 UML 类图，请你照着图把 Java 类写出来。

```text
+-----------------------------------+
|            WaterBottle            |
+-----------------------------------+
| - capacity : int                  |
| - amount : int                    |
+-----------------------------------+
| + WaterBottle(capacity : int)     |
| + getCapacity() : int             |
| + getAmount() : int               |
| + fill()                          |
| + drink(ml : int)                 |
+-----------------------------------+
```

`capacity` 是水壶最多能装多少毫升，`amount` 是现在壶里有多少毫升水。

## 任务

在 `Solution.java` 里、`public class Solution` 的**下面**，写一个类 `class WaterBottle`（前面不加 `public`，
因为一个文件里只能有一个 public 类）。按类图翻译：

1. 两个属性都是 `private int`。
2. 构造方法 `public WaterBottle(int capacity)`：保存容量；新水壶是空的，`amount` 一开始是 `0`。
3. `public int getCapacity()`、`public int getAmount()`：返回对应的属性。
4. `public void fill()`：把水壶装满，也就是让水量等于容量。
5. `public void drink(int ml)`：喝掉 `ml` 毫升，水量减少 `ml`；如果 `ml` 比剩下的水多，水量变成 `0`。

参数范围：`capacity` 在 1 到 5000 之间，`ml` 在 0 到 5000 之间。

## 示例

```java
WaterBottle b = new WaterBottle(500);
b.getCapacity();   // 500
b.getAmount();     // 0
b.fill();
b.getAmount();     // 500
b.drink(120);
b.getAmount();     // 380
b.drink(1000);
b.getAmount();     // 0（不会变成负数）
```

## 注意

- 测试只检查行为（构造方法、getter 和方法的结果）。属性必须写成 `private`，这一点测试不检查，但课程的自动评测可能会查，请照图写。
- 图上有什么就写什么：不要加图里没有的方法（比如 `setAmount`）。
- `drink(0)` 不改变水量；空水壶再 `drink` 也还是 `0`。
- `public class Solution` 里的 `main` 只是给「运行」按钮用的示例，可以随意修改。
