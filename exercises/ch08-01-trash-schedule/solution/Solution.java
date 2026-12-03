public class Solution {

    public static String binOfDay(int day) {
        String bin;
        switch (day) {
            case 1:
            case 4:
                bin = "厨余垃圾";
                break;
            case 2:
            case 5:
                bin = "可回收物";
                break;
            case 3:
                bin = "有害垃圾";
                break;
            case 6:
            case 7:
                bin = "不收垃圾";
                break;
            default:
                bin = "无效日期";
        }
        return bin;
    }

    public static void main(String[] args) {
        System.out.println(binOfDay(4));
    }
}
