public class Solution {

    public static int cost(int pages) {
        // 第 1 步：每页 20 分，用页数算出打印 1 份的价钱并返回
        return 0;
    }

    public static int cost(int pages, int copies) {
        // 第 1 步：调用只有一个参数的 cost，得到 1 份的价钱
        // 第 2 步：再乘以份数，返回总价
        return 0;
    }

    public static double cost(int pages, int copies, double rate) {
        // 第 1 步：调用有两个参数的 cost，得到原价
        // 第 2 步：原价乘以折扣率，返回打折后的价钱（结果是 double）
        return 0.0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(cost(12));         // 应该输出 240
        System.out.println(cost(12, 3));      // 应该输出 720
        System.out.println(cost(12, 3, 0.8)); // 应该输出 576.0
    }
}
