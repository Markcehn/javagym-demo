public class Solution {

    public static int warmestDay(int[] temps) {
        // 第 1 步：用一个变量记住「目前最暖那天的下标」，先假设是第一天（不要假设最高温是 0）
        // 第 2 步：从第二天开始逐天往后看
        // 第 3 步：如果这一天比目前记住的那天更暖（严格更高），就改记这一天的下标
        // 第 4 步：循环结束后返回记住的下标
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] temps = {-12, 3, -5, 1};
        System.out.println(warmestDay(temps)); // 应该输出 1
    }
}
