public class Solution {

    public static int cost(int pages) {
        return pages * 20;
    }

    public static int cost(int pages, int copies) {
        // Reuse the single-copy overload.
        return cost(pages) * copies;
    }

    public static double cost(int pages, int copies, double rate) {
        return cost(pages, copies) * rate;
    }
}
