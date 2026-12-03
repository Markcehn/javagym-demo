public class Solution {

    public static String trayMap(int rows, int cols, int seeds) {
        // 第 1 步：准备一个空字符串用来拼接结果
        // 第 2 步：外层循环一行一行地走；开始画一行之前，先判断这一行有没有种子，没有就用 break 结束
        // 第 3 步：内层循环走这一行的每一格，算出它是第几格，和 seeds 比较，拼上 o 或 .
        // 第 4 步：内层循环结束后（还在外层循环里）拼上换行符
        // 第 5 步：返回拼好的字符串
        return "?";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.print(trayMap(3, 4, 6)); // 应该输出两行：oooo 和 oo..
    }
}
