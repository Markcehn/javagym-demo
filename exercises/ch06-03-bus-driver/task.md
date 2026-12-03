# 公交车和司机

公交公司要做一个排班小工具：每辆公交车可以安排一名司机，车出发之前要确认司机有驾照。
下面的 UML 类图画了两个类和它们之间的关联，请你把两个类都写出来。

```text
+----------------------------+  driver      +------------------------------+
|            Bus             |--------------|            Driver            |
+----------------------------+ *       0..1 +------------------------------+
| - line : String            |              | - name : String              |
+----------------------------+              | - licensed : boolean         |
| + Bus(line : String)       |              +------------------------------+
| + getLine() : String       |              | + Driver(name : String,      |
| + getDriver() : Driver     |              |          licensed : boolean) |
| + assignDriver(d : Driver) |              | + getName() : String         |
| + canDepart() : boolean    |              | + hasLicense() : boolean     |
| + describe() : String      |              +------------------------------+
+----------------------------+
```

读这条连线：靠近 `Driver` 的 `0..1` 表示每辆车**最多一名**司机（也可以暂时没有）；
靠近 `Bus` 的 `*` 表示同一名司机可以排到**任意多辆**车上。线上的 `driver` 是角色名。

## 任务

在 `Solution.java` 里、`public class Solution` 的下面，写两个类 `class Bus` 和 `class Driver`（都不加 `public`）。

**Driver**

1. 两个 `private` 属性：`name`（`String`）和 `licensed`（`boolean`）。
2. 构造方法 `public Driver(String name, boolean licensed)` 保存两个参数。
3. `public String getName()` 返回名字，`public boolean hasLicense()` 返回是否有驾照。

**Bus**

1. 属性 `private String line`；另外，关联「另一端最多是 1」，所以要把它翻译成属性 `private Driver driver`（名字用角色名）。
2. 构造方法 `public Bus(String line)` 只保存线路名；新车**没有司机**，`driver` 是 `null`。
3. `public String getLine()`、`public Driver getDriver()` 返回对应的属性。
4. `public void assignDriver(Driver d)`：把这辆车的司机设为 `d`。再次调用就是换人；传入 `null` 表示取消司机。
5. `public boolean canDepart()`：有司机**并且**司机有驾照时返回 `true`，否则返回 `false`。
6. `public String describe()`：有司机时返回 `线路 + " 路：" + 司机名`，例如 `"37 路：王芳"`；没有司机时返回 `"37 路：无司机"`。
   冒号是中文冒号 `：`，`路` 前面有一个空格。

参数范围：`line` 和 `name` 都不是 `null`，也不是空字符串。

## 示例

```java
Driver wang = new Driver("王芳", true);
Bus bus = new Bus("37");
bus.getDriver();     // null
bus.canDepart();     // false（还没有司机）
bus.describe();      // "37 路：无司机"
bus.assignDriver(wang);
bus.getDriver();     // 就是 wang 这个对象
bus.canDepart();     // true
bus.describe();      // "37 路：王芳"
```

## 注意

- 没有司机时 `driver` 是 `null`，这时**不能**调用 `driver.hasLicense()` 或 `driver.getName()`，否则会抛出空指针异常。先检查 `!= null`。
- 司机没有驾照时 `canDepart()` 返回 `false`。
- `getDriver()` 要返回传进来的**同一个**对象（测试用 `==` 的意义来检查），不要新建一个 `Driver`。
- 属性要写成 `private`（测试不检查，但请照图写）；不要加图上没有的方法。
