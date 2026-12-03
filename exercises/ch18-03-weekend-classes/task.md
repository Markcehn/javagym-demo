# 周末兴趣班

少年宫周六开围棋课，周日开书法课。两门课都用签到板记学号，有的孩子签到时不放心，同一天会签两次。

期末，老师们想对一对两天的签到记录：哪些孩子两门课都来了？哪些只来了围棋课？哪些孩子只上了其中一门？

## 任务

实现下面三个方法，参数 `saturday` 是周六围棋课的签到学号，`sunday` 是周日书法课的签到学号：

1. `public static Set<Integer> bothDays(int[] saturday, int[] sunday)`：返回**两天都签到过**的学号。
2. `public static Set<Integer> onlySaturday(int[] saturday, int[] sunday)`：返回**周六签到过、但周日没有签到**的学号。
3. `public static Set<Integer> exactlyOneDay(int[] saturday, int[] sunday)`：返回**只在其中一天签到**的学号（周六有周日没有，或者周日有周六没有），并且这个集合打印出来时要按学号**从小到大**排列。

同一个学号在同一天签了几次都只算一个孩子；返回的集合里每个学号只出现一次。

输入范围：两个数组都不会是 `null`，长度 0 到 500；学号是 1 到 9999 之间的整数。

## 示例

`saturday = {12, 7, 30, 7}`，`sunday = {30, 45, 12, 8}` 时：

| 调用 | 返回（集合里的元素） |
|---|---|
| `bothDays(saturday, sunday)` | `12, 30` |
| `onlySaturday(saturday, sunday)` | `7` |
| `exactlyOneDay(saturday, sunday)` | `[7, 8, 45]`（打印出来正好是这个顺序） |

## 注意

- 前两个方法只检查集合里**有哪些学号**，不检查顺序；第三个方法会检查打印出来的顺序（`toString()` 的结果）。
- 两天没有共同的孩子时，`bothDays` 返回空集合；两天的孩子完全相同时，`onlySaturday` 和 `exactlyOneDay` 返回空集合。
- 任意一天（或两天）的签到数组为空时也要正确处理。所有方法都不能返回 `null`。
- 不要修改传进来的两个数组。
