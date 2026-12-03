## 提示 1

先按四步翻译：类名 → 属性 → 构造方法 → 其他方法。`setCurrent`、`raiseTarget` 后面没写返回类型，所以是 `void`；
`needsHeating` 返回 `boolean`，`status` 返回 `String`。

## 提示 2

构造方法只有两个参数，但三个属性都要有正确的初值：`current` 要在构造方法里单独赋成 `18`。
`raiseTarget` 先加再检查上限。`needsHeating` 用「小于」比较，相等时不算需要加热。
`status` 先根据 `needsHeating()` 的结果选出状态文字，再拼字符串。

## 提示 3

`status` 的思路：

```text
String state = "待机";
如果 needsHeating() 为 true，state = "加热中";
return room + "：" + current + "/" + target + " " + state;
```
