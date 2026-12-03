public class Solution {

    public static int totalEggs(int[][] nests) {
        int total = 0;
        for (int r = 0; r < nests.length; r++) {
            // Each row may have its own length.
            for (int c = 0; c < nests[r].length; c++) {
                total += nests[r][c];
            }
        }
        return total;
    }

    public static void main(String[] args) {
        int[][] nests = {{2, 0, 3}, {1, 4, 1}};
        System.out.println(totalEggs(nests));
    }
}
