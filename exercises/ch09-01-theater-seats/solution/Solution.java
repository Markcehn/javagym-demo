public class Solution {

    public static int totalSeats(int rows, int first, int extra) {
        int total = 0;
        // Row numbers run from 1 to rows inclusive.
        for (int row = 1; row <= rows; row++) {
            total += first + (row - 1) * extra;
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(totalSeats(4, 10, 2)); // 52
    }
}
