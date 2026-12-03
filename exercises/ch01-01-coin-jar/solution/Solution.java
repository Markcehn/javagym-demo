public class Solution {

    public static int totalJiao(int yuan, int wuJiao, int yiJiao) {
        // Convert every coin type to jiao, then add them up.
        int fromYuan = yuan * 10;
        int fromWuJiao = wuJiao * 5;
        return fromYuan + fromWuJiao + yiJiao;
    }
}
