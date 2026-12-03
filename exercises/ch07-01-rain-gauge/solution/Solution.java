public class Solution {

    public static String rainLevel(int mm) {
        // Check from the heaviest level down so each branch only needs one comparison.
        if (mm >= 50) {
            return "暴雨";
        } else if (mm >= 25) {
            return "大雨";
        } else if (mm >= 10) {
            return "中雨";
        } else if (mm >= 1) {
            return "小雨";
        } else {
            return "无雨";
        }
    }

    public static void main(String[] args) {
        System.out.println(rainLevel(30));
    }
}
