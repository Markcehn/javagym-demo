public class Solution {

    public static int countWateredDays(String log) {
        // 第 1 步：先处理 log 是 null 的情况，直接返回 0（null 上不能调用任何方法）
        // 第 2 步：准备一个计数变量，用下标循环从 0 走到最后一个字符
        // 第 3 步：用 charAt 取出当前字符，如果是大写 W 或小写 w，计数加 1
        // 第 4 步：循环结束后返回计数
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(countWateredDays("W..W.W")); // 应该输出 3
    }
}
