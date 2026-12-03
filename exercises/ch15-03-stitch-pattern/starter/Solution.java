public class Solution {

    public static int[][] rotateClockwise(int[][] pattern) {
        // 第 1 步：图样一行都没有时，直接返回一个行数为 0 的二维数组
        // 第 2 步：记下原图样的行数和列数，新建一个「行列互换」大小的二维数组
        // 第 3 步：用两层循环走遍原图样的每一格，想清楚这一格在新图样里落到第几行、第几列
        //         （提示：原来的第 0 行要去新图样的最后一列）
        // 第 4 步：返回新数组，不要改动原来的 pattern
        return new int[0][0];
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[][] pattern = {{1, 2, 3}, {4, 5, 6}};
        int[][] rotated = rotateClockwise(pattern);
        for (int r = 0; r < rotated.length; r++) {
            for (int c = 0; c < rotated[r].length; c++) {
                System.out.print(rotated[r][c] + " ");
            }
            System.out.println();
        }
        // 应该输出三行：4 1 / 5 2 / 6 3
    }
}
