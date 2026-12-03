# 画板的撤销记录

一个儿童画板小程序，每画一笔就把这一笔的名字（如 `"红色圆圈"`）记下来。按「撤销」时，最先被撤掉的是**最后画的那一笔**，再按一次，撤掉的是倒数第二笔……这正好是一个栈：后进先出。

`Solution.java` 里已经有一个 `UndoHistory` 类，里面用一个 `List` 存数据（栈底是列表的开头，栈顶是列表的末尾）：

```java
class UndoHistory {
    private final List<String> strokes = new ArrayList<>();   // 已经写好
    ...
}
```

## 任务

给 `UndoHistory` 补上五个方法：

| 方法 | 做什么 |
|---|---|
| `public void push(String stroke)` | 记下新画的一笔，放到栈顶 |
| `public String pop()` | 撤销：拿走栈顶那一笔并返回它；**栈是空的就返回 `null`** |
| `public String peek()` | 只看一眼栈顶那一笔，**不拿走**；栈是空的就返回 `null` |
| `public boolean isEmpty()` | 没有任何记录时返回 `true` |
| `public int size()` | 现在一共记着几笔 |

输入范围：`stroke` 不会是 `null`；测试最多连续调用 100 次方法。

## 示例

```java
UndoHistory h = new UndoHistory();
h.push("红色圆圈");
h.push("蓝色直线");
h.push("黄色星星");
```

| 接着调用 | 返回 |
|---|---|
| `h.size()` | `3` |
| `h.peek()` | `"黄色星星"`（栈里仍然是 3 笔） |
| `h.pop()` | `"黄色星星"` |
| `h.pop()` | `"蓝色直线"` |
| `h.size()` | `1` |
| `h.pop()` | `"红色圆圈"` |
| `h.isEmpty()` | `true` |
| `h.pop()` | `null`（已经没有可以撤销的了） |
| `h.peek()` | `null` |

## 注意

- 新建的 `UndoHistory` 是空的：`isEmpty()` 是 `true`，`size()` 是 `0`，`pop()` 和 `peek()` 都返回 `null`。
- 空栈上 `pop()` 不能抛出异常；之后再 `push` 也要正常工作。
- `peek()` 不能改变栈的内容，连续调用多次结果都一样。
- 栈顶是列表的**最后一个**元素，不是第一个。
- 不要使用 `java.util.Stack`，也不要用 Java 21 才有的 `removeLast()`、`getLast()`。
