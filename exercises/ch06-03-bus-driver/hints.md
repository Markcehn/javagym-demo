## 提示 1

先写简单的 `Driver`：两个属性、一个构造方法、两个 getter。`Bus` 除了框里的 `line`，
还要把连线翻译成一个属性：另一端的多重性是 `0..1`，所以只需要一个 `Driver` 类型的属性。

## 提示 2

`driver` 属性的默认值是 `null`，构造方法里不用管它。`assignDriver` 只是把参数存起来，存的是对象的引用。
`canDepart` 和 `describe` 都要**先**判断 `driver` 是不是 `null`，只有不是 `null` 时才能调用它的方法。

## 提示 3

`canDepart` 的思路：

```text
如果 driver == null，返回 false;
否则返回 driver.hasLicense();
```

`describe` 同样先判断 `null`，再分别拼出 `line + " 路：无司机"` 或带司机名的那种。
