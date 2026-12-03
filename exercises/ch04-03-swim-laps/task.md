# 游泳馆的圈数记录

游泳馆给每位会员发一个记圈手环。不同的泳池长度不一样（有 25 米的，也有 50 米的），
手环记下会员在**自己那个泳池**一共游了几个来回单程（下面叫「趟」），再换算成米和公里。

另外，前台有两个和具体会员**无关**的小工具：「游 X 米在 Y 米长的池子里要几趟」和「米换公里」。
它们属于整个类，应该写成**静态方法**；和某位会员有关的功能写成**实例方法**。

请写出类 `Swimmer`，写在 `Solution.java` 里 `public class Solution` 的后面，写成不带 `public` 的 `class Swimmer`。

## 任务

在类 `Swimmer` 中，自己声明需要的 `private` 属性（姓名、泳池长度、一共游了几趟），然后实现：

1. 构造方法 `Swimmer(String name, int poolLength)`：会员姓名和泳池长度（米），游过的趟数从 0 开始。
2. `public String getName()`：返回姓名。
3. `public void swim(int laps)`：又游了 `laps` 趟，累加到总趟数上。
4. `public int getLaps()`：返回一共游了几趟。
5. `public int getDistance()`：返回一共游了多少米（总趟数 × 泳池长度）。
6. `public static int lapsFor(int meters, int poolLength)`：静态方法，返回在长 `poolLength` 米的池子里游 `meters` 米需要几个**完整**的趟，不足一趟的部分舍去。
7. `public static double metersToKm(int meters)`：静态方法，把米换成公里，保留小数（例如 `1250` 米是 `1.25`）。
8. `public double getDistanceKm()`：实例方法，返回一共游了多少公里。请在这里**调用** `metersToKm`，不要把换算再写一遍。

参数范围：`poolLength` 在 1 到 100 之间；`laps` 在 0 到 200 之间；`meters` 在 0 到 100000 之间。

## 示例

```java
Swimmer s = new Swimmer("陈静", 25);
s.swim(20);
s.swim(6);
s.getLaps();                  // 26
s.getDistance();              // 650
s.getDistanceKm();            // 0.65
Swimmer.lapsFor(1000, 50);    // 20
Swimmer.lapsFor(110, 25);     // 4（第 5 趟没游完，不算）
Swimmer.metersToKm(1250);     // 1.25
```

## 注意

- 新会员还没游时，趟数、米数都是 `0`，公里数是 `0.0`。
- `swim(0)` 不改变趟数；`lapsFor(0, 25)` 返回 `0`；`metersToKm(0)` 返回 `0.0`。
- 静态方法通过类名调用，例如 `Swimmer.lapsFor(...)`，不需要先创建会员对象。
- 测试会同时创建**好几位**会员，泳池长度和趟数必须各算各的。
