public class Solution {

    public static String cupLabel(int ml, boolean hot) {
        // Special cases first, before the general size chain.
        if (ml == 0) {
            return "容量无效";
        }
        if (hot && ml > 500) {
            return "热饮没有大杯";
        }
        String size;
        if (ml <= 350) {
            size = "小杯";
        } else if (ml <= 500) {
            size = "中杯";
        } else {
            size = "大杯";
        }
        String temperature = hot ? "热" : "冰";
        return size + "·" + temperature;
    }

    public static void main(String[] args) {
        System.out.println(cupLabel(400, false));
    }
}
