public class Solution {

    public static String reserve(String studentId, int hour, boolean weekend) {
        // 第 1 步：检查学号是否无效（null 或长度不对）；想清楚两个条件的先后顺序，避免空指针异常
        // 第 2 步：根据 weekend 判断 hour 是否在对应的开放时间内，用 && 组合「不早于开门」和「不晚于最后可预约的整点」
        // 第 3 步：不在开放时间就返回对应提示，否则返回 "预约成功"
        return "";
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(reserve("20240123", 10, false)); // 应该输出 预约成功
    }
}
