public class Solution {

    public static String batteryLife(int capacity, double current) {
        // The double operand makes the whole division floating-point.
        int totalMinutes = (int) (capacity * 60 / current);
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        return hours + " 小时 " + minutes + " 分钟";
    }

    public static void main(String[] args) {
        System.out.println(batteryLife(3000, 400.0));
    }
}
