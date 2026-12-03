# 房间温控器

小雨家装了智能温控器，每个房间一个。开发文档里只有一张 UML 类图，请你把它翻译成 Java 类。

```text
+------------------------------------------+
|                Thermostat                |
+------------------------------------------+
| - room : String                          |
| - target : int                           |
| - current : int                          |
+------------------------------------------+
| + Thermostat(room : String,              |
|              target : int)               |
| + getRoom() : String                     |
| + getTarget() : int                      |
| + getCurrent() : int                     |
| + setCurrent(value : int)                |
| + raiseTarget(step : int)                |
| + needsHeating() : boolean               |
| + status() : String                      |
+------------------------------------------+
```

`target` 是目标温度，`current` 是传感器测到的当前温度，单位都是摄氏度（整数）。

## 任务

在 `Solution.java` 里、`public class Solution` 的下面，写一个类 `class Thermostat`（不加 `public`），三个属性都是 `private`。

1. 构造方法 `public Thermostat(String room, int target)`：保存房间名和目标温度；**当前温度一开始是 `18`**。
2. `getRoom()`、`getTarget()`、`getCurrent()`：返回对应的属性。
3. `public void setCurrent(int value)`：把当前温度改成 `value`。
4. `public void raiseTarget(int step)`：目标温度加上 `step`；如果结果超过 `28`，就设为 `28`。
5. `public boolean needsHeating()`：当前温度**低于**目标温度时返回 `true`，相等或更高时返回 `false`。
6. `public String status()`：返回 `房间名：当前/目标 加热中`，不需要加热时把最后的 `加热中` 换成 `待机`。
   冒号是中文冒号 `：`，`/` 两边没有空格，温度和状态之间有一个空格。请在这里调用 `needsHeating()`。

参数范围：构造时 `target` 在 16 到 28 之间；`value` 在 -10 到 40 之间；`step` 在 0 到 20 之间；`room` 不是 `null`。

## 示例

```java
Thermostat t = new Thermostat("客厅", 22);
t.getCurrent();      // 18
t.needsHeating();    // true
t.status();          // "客厅：18/22 加热中"
t.setCurrent(23);
t.status();          // "客厅：23/22 待机"
t.raiseTarget(10);
t.getTarget();       // 28（22 + 10 = 32，超过 28）
```

## 注意

- 当前温度**等于**目标温度时不需要加热，`needsHeating()` 返回 `false`。
- 当前温度可以是负数（例如阳台冬天 `-3` 度），拼接字符串时照常显示负号。
- 属性要写成 `private`（测试不检查，但请照图写）；不要加图上没有的方法。
