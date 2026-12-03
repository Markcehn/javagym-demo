public class Solution {

    public static int toSeconds(int minutes, int seconds) {
        // 第 1 步：1 分钟是 60 秒，先把分钟换算成秒
        // 第 2 步：再加上剩下的秒数，返回总秒数
        return 0;
    }

    public static String formatTime(int totalSeconds) {
        // 第 1 步：用整数除法求出有几分钟，用取余求出剩下几秒
        // 第 2 步：把剩下的秒数拆成十位数字和个位数字（还是除法和取余）
        // 第 3 步：按「分钟、冒号、十位、个位」拼成字符串返回，小心别让两个数字先相加
        return "";
    }

    public static String pace(int minutes, int seconds, int km) {
        // 第 1 步：调用 toSeconds 得到总秒数
        // 第 2 步：总秒数除以公里数，得到每公里的秒数（整数除法会舍去零头）
        // 第 3 步：把每公里的秒数交给 formatTime，返回它的结果
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(pace(25, 35, 5)); // 应该输出 5:07
    }
}
