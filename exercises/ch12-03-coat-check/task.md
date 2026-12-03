# 音乐会衣帽间

音乐厅的衣帽间有一排挂钩，从 0 开始编号。客人寄存大衣时，工作人员在挂钩的小卡片上写下客人的名字；
没挂衣服的挂钩卡片是空的。整排挂钩用一个 `String[]` 表示：`hooks[i]` 是第 `i` 号挂钩上写的名字，空挂钩是 `null`。

散场时客人报出自己的名字来取大衣。工作人员写字很随意，`"Jonas"` 可能被写成 `"JONAS"` 或 `"jonas"`，
所以**比较名字时不区分大小写**。

## 任务

实现方法 `public static int findHook(String[] hooks, String guest)`：
返回第一个写着 `guest` 名字（不区分大小写）的挂钩编号；找不到返回 `-1`。

输入范围：`hooks` 不会是 `null`，长度在 0 到 50 之间，元素可能是 `null`，非 `null` 的名字都不是空字符串；
`guest` 可能是 `null` 或空字符串 `""`。

## 示例

| 调用 | 返回 |
|---|---|
| `findHook(new String[]{"Mila", null, "Jonas", "Ida"}, "Jonas")` | `2` |
| `findHook(new String[]{"Mila", null, "JONAS", "Ida"}, "jonas")` | `2` |
| `findHook(new String[]{"Mila", null, "Jonas", "Ida"}, "Paul")` | `-1` |

## 注意

- 名字要**整个相同**（只是大小写可以不同），`"Ida"` 和 `"Idalia"` 不是同一个人。
- 名字是在运行时拼出来或读进来的字符串，比较内容不能用 `==`。
- 第 0 号和最后一个挂钩也可能是要找的那个。
- 空挂钩（`null`）要跳过，不能抛出 `NullPointerException`。
- 同一个名字出现多次时，返回编号最小的那个。
- `hooks` 是空数组、`guest` 是 `null` 或 `""` 时，返回 `-1`。
