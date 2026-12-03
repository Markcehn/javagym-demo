public class Solution {

    public static long lifetimeBeats(int beatsPerMinute, int years) {
        // 第 1 步：算出一年有多少分钟（60 分钟 × 24 小时 × 365 天），用 long 变量保存
        // 第 2 步：想一想，参与乘法的数里如果全是 int，结果会不会在乘的过程中溢出
        // 第 3 步：用一年的分钟数、每分钟心跳次数和年数算出总次数，用 return 返回
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(lifetimeBeats(70, 80)); // 应该输出 2943360000
    }
}
