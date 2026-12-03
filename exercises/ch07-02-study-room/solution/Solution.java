public class Solution {

    public static String reserve(String studentId, int hour, boolean weekend) {
        // The null check must come first: || short-circuits before length() is called.
        if (studentId == null || studentId.length() != 8) {
            return "学号无效";
        }
        boolean open;
        if (weekend) {
            open = hour >= 9 && hour <= 17;
        } else {
            open = hour >= 8 && hour <= 21;
        }
        if (!open) {
            return "不在开放时间";
        }
        return "预约成功";
    }

    public static void main(String[] args) {
        System.out.println(reserve("20240123", 10, false));
    }
}
