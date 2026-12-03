public class Solution {

    public static int volumeCm3(int length, int width, int height) {
        // 第 1 步：长方体的容积等于三条边相乘，单位是立方厘米
        // 第 2 步：用 return 把算出的容积交回给调用者
        return 0;
    }

    public static int liters(int length, int width, int height) {
        // 第 1 步：调用上面的 volumeCm3，把三个参数原样传过去，得到立方厘米数
        // 第 2 步：1 升 = 1000 立方厘米，想一想哪种除法会自动舍去不足 1 升的部分
        // 第 3 步：返回得到的整升数
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(volumeCm3(60, 30, 40)); // 应该输出 72000
        System.out.println(liters(60, 30, 40));    // 应该输出 72
    }
}
