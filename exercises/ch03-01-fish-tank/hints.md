## 提示 1

两个方法都要有返回值，用 `return` 把结果交回去。`liters` 可以直接调用 `volumeCm3` 拿到立方厘米数，
就像 `main` 调用方法一样，写方法名再加括号和实参。

## 提示 2

两个 `int` 相除是整数除法，小数部分会被直接舍去，正好满足"不足 1 升舍去"。
调用 `volumeCm3` 时，把 `liters` 自己收到的三个参数按同样的顺序传进去。

## 提示 3

`liters` 的思路：

```text
int cm3 = 调用 volumeCm3，传入 length、width、height;
return cm3 除以 1000（整数除法）;
```
