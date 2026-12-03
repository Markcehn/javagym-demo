public class Solution {

    public static String shelfCode(char zone, int shelf, char layer) {
        // 第 1 步：确认结果的类型是 String，分隔符短横线要写成字符串（双引号），而不是 char（单引号）
        // 第 2 步：按「区号、短横线、货架号、短横线、层号」的顺序用 + 把它们连起来
        // 第 3 步：用 return 返回拼好的字符串，并用 main 里的例子检查有没有变成一串数字
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(shelfCode('B', 7, 'c')); // 应该输出 B-7-c
    }
}
