# 过敏原核对

小区食堂每天会在每道菜旁边贴一张配料卡。阿杰对好几种食材过敏，每次打饭前都要把配料卡和自己的过敏清单对一遍，很费眼睛。

请帮阿杰写一个小工具：给出一道菜的配料和他的过敏清单，找出这道菜里**他碰不得**的配料。

## 任务

实现方法 `public static List<String> dangerousIngredients(String[] ingredients, String[] allergies)`：

- 按 `ingredients` 数组里的**先后顺序**，把同时出现在 `allergies` 里的配料放进一个新的列表并返回。
- 配料卡上同一种配料可能写了不止一次（比如主料和酱汁里都有），返回的列表里每种配料**只出现一次**，位置按它在 `ingredients` 里第一次出现的位置。
- 配料名**完全相同**才算同一种：`"Milk"` 和 `"milk"` 是两种不同的写法。

输入范围：两个数组都不会是 `null`，长度 0 到 500；元素不会是 `null`，也不会是空字符串。`allergies` 里也可能有重复。

## 示例

| 调用 | 返回 |
|---|---|
| `dangerousIngredients(new String[]{"米饭", "花生", "鸡肉", "芝麻"}, new String[]{"芝麻", "虾", "花生"})` | `[花生, 芝麻]` |
| `dangerousIngredients(new String[]{"虾", "豆腐", "虾"}, new String[]{"虾"})` | `[虾]` |
| `dangerousIngredients(new String[]{"米饭", "青菜"}, new String[]{})` | `[]` |

## 注意

- 返回列表的顺序跟随 `ingredients`，不是跟随 `allergies`。
- 没有一种配料在过敏清单上、配料为空数组、或者过敏清单为空数组时，都返回**空列表**，不能返回 `null`。
- 不要修改传进来的两个数组。
