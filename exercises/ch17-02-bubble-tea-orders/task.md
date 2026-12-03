# 奶茶店取餐号

街角的奶茶店用一块屏幕显示等待取餐的号码。店员在程序里用一个 `List<Integer>` 记录队伍：下标 0 是排在最前面的号码，越往后排得越晚。

你要写三个小方法，帮店员维护这块屏幕。三个方法都**直接修改**传进来的列表 `orders`。

## 任务

1. `public static int changeOrder(List<Integer> orders, int position, int newNumber)`：
   顾客改了单，把下标 `position` 上的号码换成 `newNumber`，返回**被换掉的旧号码**。
   输入保证 `0 <= position < orders.size()`。
2. `public static int callNext(List<Integer> orders)`：
   叫号：把排在最前面（下标 0）的号码从列表里删掉，并返回这个号码。
   列表为空时不做任何修改，返回 `-1`。
3. `public static boolean cancelOrder(List<Integer> orders, int number)`：
   顾客退单：删掉列表里**第一个等于** `number` 的号码，返回 `true`；
   列表里没有这个号码时不做任何修改，返回 `false`。注意 `number` 是**号码**，不是下标。

输入范围：号码都在 1 到 999 之间，列表长度 0 到 50，列表里的元素不会是 `null`；号码可能重复（打印机偶尔会出重复的号）。

## 示例

| 调用前 `orders` | 调用 | 返回 | 调用后 `orders` |
|---|---|---|---|
| `[12, 15, 18]` | `changeOrder(orders, 1, 40)` | `15` | `[12, 40, 18]` |
| `[12, 15, 18]` | `callNext(orders)` | `12` | `[15, 18]` |
| `[]` | `callNext(orders)` | `-1` | `[]` |
| `[3, 1, 2]` | `cancelOrder(orders, 1)` | `true` | `[3, 2]` |
| `[3, 1, 2]` | `cancelOrder(orders, 7)` | `false` | `[3, 1, 2]` |

## 注意

- `cancelOrder(orders, 1)` 要删的是**号码 1**，不是下标 1 上的元素。测试里的号码有时恰好也是合法下标，有时比列表长度还大。
- 号码重复时，`cancelOrder` 只删排在最前面的那一个。
- 号码不存在时，`cancelOrder` 不能删掉任何元素，也不能抛出异常。
