## 提示 1

属性写在类里面、方法外面，前面加 `private`。构造方法负责在 `new` 的时候给属性赋值，getter 只负责把属性返回。

## 提示 2

构造方法的参数名和属性名一样时，单写 `receiver` 指的是**参数**；要给属性赋值得写 `this.receiver`。
属性**不要**加 `static`，否则所有包裹会共用同一份收件人和重量。

## 提示 3

```text
private String receiver;      // 重量的属性同理
构造方法里：this.receiver = receiver;
getLabel：返回 收件人 + ":" + 重量 + "g"
```
