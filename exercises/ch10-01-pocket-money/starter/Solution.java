public class Solution {

    public static int finalBalance(int start, int[] changes) {
        // 第 1 步：准备一个变量记录当前余额，一开始等于周初的钱
        // 第 2 步：用 for-each 循环依次取出数组里的每一笔变化
        // 第 3 步：把每一笔变化加到余额上（负数加上去就相当于减钱）
        // 第 4 步：循环结束后返回余额
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] week = {20, -12, 5};
        System.out.println(finalBalance(15, week)); // 应该输出 28
    }
}
