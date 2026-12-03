public class Solution {

    public static String batteryLife(int capacity, double current) {
        // 第 1 步：按「容量 × 60 ÷ 电流」算出分钟数，这一步要让 double 参与运算，保留小数
        // 第 2 步：用强制转换把分钟数变成 int，小数部分被砍掉（不是四舍五入）
        // 第 3 步：用整数除法和取余，把总分钟数拆成小时数和剩下的分钟数
        // 第 4 步：按「小时数 小时 分钟数 分钟」的格式拼接字符串并返回
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(batteryLife(3000, 400.0)); // 应该输出 7 小时 30 分钟
    }
}
