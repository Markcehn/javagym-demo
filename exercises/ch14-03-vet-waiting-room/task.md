# 宠物医院候诊表

宠物医院的前台用一个数组 `Pet[] queue` 记录候诊的宠物。数组长度固定（比如 10 个位置），
只有**前 `count` 个位置**登记了宠物，后面的位置都是 `null`。

每只宠物有名字 `name` 和紧急程度 `urgency`（1 到 5，数字越大越紧急）。医生想按下面的规则重新排候诊顺序：

1. **紧急程度高的排在前面**；
2. 紧急程度相同时，**按名字的字母顺序**（用 `String` 的 `compareTo` 比较）排，字母顺序靠前的在前。

`Pet` 类已经写在 `Solution.java` 里（`public class Solution` 后面），不要修改它。

## 任务

实现方法 `public static void sortQueue(Pet[] queue, int count)`：
按上面的规则把 `queue` 的前 `count` 个元素**原地**排好，方法不返回任何值。

输入范围：`queue` 不会是 `null`，长度在 0 到 20 之间；`0 <= count <= queue.length`；
前 `count` 个元素都不是 `null`，名字不是 `null`、互不相同，只由英文字母组成，首字母大写、其余小写；
从下标 `count` 开始的元素都是 `null`。

## 示例

用 `名字/紧急程度` 表示一只宠物，`null` 表示空位：

| 调用前的 `queue` | `count` | 调用后的 `queue` |
|---|---|---|
| `{Bobo/2, Mimi/5, Kiki/3, null, null}` | `3` | `{Mimi/5, Kiki/3, Bobo/2, null, null}` |
| `{Toto/4, Lulu/1, Coco/4, Fifi/4}` | `4` | `{Coco/4, Fifi/4, Toto/4, Lulu/1}` |

## 注意

- 只有紧急程度**相等**时才比较名字。
- 只排前 `count` 个位置；后面的 `null` 要保持在原处，访问它们的字段会抛出 `NullPointerException`。
- `count` 为 `0` 或 `1` 时什么都不用做；数组也可能已经排好。
- 直接交换数组里的引用，不要创建新的 `Pet` 对象（测试会检查排序后还是原来那些对象）。
