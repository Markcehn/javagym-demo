public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        WaterBottle b = new WaterBottle(500);
        b.fill();
        b.drink(120);
        System.out.println(b.getAmount()); // 应该输出 380
    }
}

class WaterBottle {
    // 第 1 步：照着类图第 2 栏写两个属性，注意 - 表示 private，并且 Java 是「类型 名字」

    public WaterBottle(int capacity) {
        // 第 2 步：把参数保存到属性里，参数和属性同名时要用 this 区分；水量不用管，默认就是 0
    }

    public int getCapacity() {
        // 第 3 步：返回容量属性
        return 0;
    }

    public int getAmount() {
        // 第 3 步：返回水量属性
        return 0;
    }

    public void fill() {
        // 第 4 步：装满就是让水量等于容量
    }

    public void drink(int ml) {
        // 第 5 步：先把水量减去 ml
        // 第 6 步：用 if 检查水量是不是变成了负数，是的话改成 0
    }
}
