public class Solution {

    public static int[][] rotateClockwise(int[][] pattern) {
        int rows = pattern.length;
        if (rows == 0) {
            return new int[0][0];
        }
        int cols = pattern[0].length;
        // Rotated grid swaps the dimensions.
        int[][] rotated = new int[cols][rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                // Row r becomes column (rows - 1 - r); column c becomes row c.
                rotated[c][rows - 1 - r] = pattern[r][c];
            }
        }
        return rotated;
    }

    public static void main(String[] args) {
        int[][] pattern = {{1, 2, 3}, {4, 5, 6}};
        int[][] rotated = rotateClockwise(pattern);
        for (int r = 0; r < rotated.length; r++) {
            for (int c = 0; c < rotated[r].length; c++) {
                System.out.print(rotated[r][c] + " ");
            }
            System.out.println();
        }
    }
}
