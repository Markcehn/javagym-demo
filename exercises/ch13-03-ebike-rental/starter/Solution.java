public class Solution {

    public static EBike pickBike(EBike[] bikes, String station) {
        // 第 1 步：准备一个变量表示「目前最好的车」，一开始还没有合格的车，所以设为 null
        // 第 2 步：逐个查看每辆车：先跳过 null 空位，再检查站点内容是否相同、是否没被预订
        // 第 3 步：对合格的车：如果目前还没有最好的车，或者它的电量严格更高，就把它记为目前最好的车
        // 第 4 步：循环结束后返回记下的车（一辆都不合格时它仍然是 null）
        return new EBike("?", "?", -1, false);
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        EBike[] bikes = {
            new EBike("E-11", "东门", 90, true),
            null,
            new EBike("E-12", "南湖", 95, false),
            new EBike("E-13", "东门", 40, false),
            new EBike("E-14", "东门", 75, false)
        };
        EBike best = pickBike(bikes, "东门");
        if (best != null) {
            System.out.println(best.code); // 应该输出 E-14
        } else {
            System.out.println("没有合适的车");
        }
    }
}

class EBike {
    String code;
    String station;
    int battery;
    boolean reserved;

    EBike(String code, String station, int battery, boolean reserved) {
        this.code = code;
        this.station = station;
        this.battery = battery;
        this.reserved = reserved;
    }
}
