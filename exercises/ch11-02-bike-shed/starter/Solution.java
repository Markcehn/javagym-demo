import java.util.Arrays;

public class Solution {

    public static int[] platesInShed(Bike[] shed) {
        // 第 1 步：先遍历一遍车棚，数出有几个车位不是 null
        // 第 2 步：用这个数量作为长度，new 一个新的 int 数组
        // 第 3 步：再遍历一遍车棚，遇到不是 null 的车位，就把车牌号放进新数组的下一个位置
        //         （需要另一个变量记住新数组已经放到第几格）
        // 第 4 步：返回新数组
        return new int[0];
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Bike[] shed = {new Bike(305), null, new Bike(118), null};
        System.out.println(Arrays.toString(platesInShed(shed))); // 应该输出 [305, 118]
    }
}

class Bike {
    int plate;

    Bike(int plate) {
        this.plate = plate;
    }
}
