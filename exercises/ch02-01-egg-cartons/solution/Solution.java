public class Solution {

    public static String packEggs(int eggs) {
        int boxes = eggs / 12;
        int left = eggs % 12;
        return boxes + " 盒，剩 " + left + " 个";
    }

    public static void main(String[] args) {
        System.out.println(packEggs(41));
    }
}
