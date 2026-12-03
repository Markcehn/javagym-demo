## 提示 1

和某位会员有关的（游了几趟、游了多少米）要用属性，写成实例方法；`lapsFor` 和 `metersToKm` 只靠参数就能算，
写成 `static` 方法，用 `Swimmer.lapsFor(...)` 这样的类名来调用。静态方法里不能用 `this` 和属性。

## 提示 2

`swim` 的参数名和属性名如果都叫 `laps`，累加时要写 `this.laps`，否则改的是参数。
`lapsFor` 用整数除法正好舍去不完整的一趟；`metersToKm` 要得到小数，得让除法里至少有一边是 `double`。
`getDistanceKm` 里可以直接调用本类的 `metersToKm` 和 `getDistance`。

## 提示 3

`getDistanceKm` 不用自己再算一遍：把 `getDistance()` 的结果交给 `metersToKm(...)` 就行，一行写完。
`metersToKm` 里写 `/ 1000` 和 `/ 1000.0` 结果不同，想想 400 米时各得多少。
