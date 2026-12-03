import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：2×2 图样")
    void example() {
        int[][] pattern = {{1, 2}, {3, 4}};
        assertArrayEquals(new int[][]{{3, 1}, {4, 2}}, Solution.rotateClockwise(pattern),
                "rotateClockwise({{1, 2}, {3, 4}}) 应该返回 {{3, 1}, {4, 2}}");
    }

    @Test
    @DisplayName("3×3 图样（示例之外的数据）")
    void otherSquare() {
        int[][] pattern = {{11, 12, 13}, {21, 22, 23}, {31, 32, 33}};
        int[][] expected = {{31, 21, 11}, {32, 22, 12}, {33, 23, 13}};
        assertArrayEquals(expected, Solution.rotateClockwise(pattern),
                "rotateClockwise({{11, 12, 13}, {21, 22, 23}, {31, 32, 33}}) 应该返回 "
                        + "{{31, 21, 11}, {32, 22, 12}, {33, 23, 13}}（注意不是转置，也不是逆时针）");
    }

    @Test
    @DisplayName("长方形图样：行列互换")
    void nonSquare() {
        int[][] wide = {{1, 2, 3}, {4, 5, 6}};
        int[][] r1 = Solution.rotateClockwise(wide);
        assertEquals(3, r1.length, "2 行 3 列的图样转完应该有 3 行");
        assertArrayEquals(new int[][]{{4, 1}, {5, 2}, {6, 3}}, r1,
                "rotateClockwise({{1, 2, 3}, {4, 5, 6}}) 应该返回 {{4, 1}, {5, 2}, {6, 3}}");
        int[][] tall = {{8, 0}, {5, 9}, {2, 7}, {6, 4}};
        int[][] r2 = Solution.rotateClockwise(tall);
        assertEquals(2, r2.length, "4 行 2 列的图样转完应该有 2 行");
        assertArrayEquals(new int[][]{{6, 2, 5, 8}, {4, 7, 9, 0}}, r2,
                "rotateClockwise({{8, 0}, {5, 9}, {2, 7}, {6, 4}}) 应该返回 {{6, 2, 5, 8}, {4, 7, 9, 0}}");
    }

    @Test
    @DisplayName("一格、一行、一列")
    void smallShapes() {
        assertArrayEquals(new int[][]{{42}}, Solution.rotateClockwise(new int[][]{{42}}),
                "只有一格 {{42}}，转完还是 {{42}}");
        assertArrayEquals(new int[][]{{7}, {8}, {9}}, Solution.rotateClockwise(new int[][]{{7, 8, 9}}),
                "一行 {{7, 8, 9}} 转完应该是一列 {{7}, {8}, {9}}");
        assertArrayEquals(new int[][]{{3, 2, 1}}, Solution.rotateClockwise(new int[][]{{1}, {2}, {3}}),
                "一列 {{1}, {2}, {3}} 转完应该是一行 {{3, 2, 1}}");
    }

    @Test
    @DisplayName("空图样，以及不修改原图样")
    void emptyAndUnchanged() {
        int[][] empty = Solution.rotateClockwise(new int[0][0]);
        assertEquals(0, empty.length, "rotateClockwise(new int[0][0]) 应该返回行数为 0 的数组，不能抛出异常");
        int[][] pattern = {{1, 2, 3}, {4, 5, 6}};
        int[][] rotated = Solution.rotateClockwise(pattern);
        assertArrayEquals(new int[][]{{1, 2, 3}, {4, 5, 6}}, pattern,
                "调用之后，传入的图样应该保持 {{1, 2, 3}, {4, 5, 6}} 不变");
        assertArrayEquals(new int[][]{{4, 1}, {5, 2}, {6, 3}}, rotated,
                "应该返回旋转后的新图样 {{4, 1}, {5, 2}, {6, 3}}");
    }
}
