# 快递柜里的包裹

小区门口新装了一排快递柜。每个放进柜子的包裹都要记下两样信息：**收件人**和**重量（克）**，
柜子的小屏幕上还要显示一张标签，例如 `王芳:1200g`。

请你写出包裹的「图纸」：类 `Parcel`。它和 `public class Solution` 写在同一个文件 `Solution.java` 里，
放在 `Solution` 的后面，写成**不带 `public`** 的 `class Parcel`。

## 任务

在类 `Parcel` 中：

1. 声明两个 `private` 属性：收件人（`String`）和重量（`int`，单位克）。属性名自己取。
2. 实现构造方法 `Parcel(String receiver, int weight)`：把两个参数保存到这个对象自己的属性里。
3. 实现 getter `public String getReceiver()`：返回收件人。
4. 实现 getter `public int getWeight()`：返回重量。
5. 实现方法 `public String getLabel()`：返回标签，格式为 `收件人:重量g`（英文冒号，末尾小写字母 `g`，中间没有空格）。

参数范围：`receiver` 是不为空的字符串；`weight` 在 0 到 30000 之间（包含两端）。

## 示例

```java
Parcel p = new Parcel("王芳", 1200);
p.getReceiver();   // "王芳"
p.getWeight();     // 1200
p.getLabel();      // "王芳:1200g"
```

## 注意

- 重量为 `0`（空信封）时标签是 `收件人:0g`。
- 测试会先后创建**好几个**包裹，每个包裹必须记住**自己的**收件人和重量，互不影响。
- 构造方法的参数名和属性名相同时，别忘了用 `this` 区分。
