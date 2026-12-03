import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：两位会员、三条线路")
    void example() {
        int[][] attempts = {{3, 0, 2}, {1, 4, 0}};
        assertArrayEquals(new int[]{4, 4, 2}, Solution.attemptsPerRoute(attempts),
                "attemptsPerRoute({{3, 0, 2}, {1, 4, 0}}) 应该返回 {4, 4, 2}");
    }

    @Test
    @DisplayName("另一节课（示例之外的数据）")
    void otherSession() {
        int[][] attempts = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        assertArrayEquals(new int[]{12, 15, 18}, Solution.attemptsPerRoute(attempts),
                "attemptsPerRoute({{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}) 应该返回 {12, 15, 18}（按列求和，不是按行）");
        int[][] zeros = {{0, 50}, {0, 50}};
        assertArrayEquals(new int[]{0, 100}, Solution.attemptsPerRoute(zeros),
                "attemptsPerRoute({{0, 50}, {0, 50}}) 应该返回 {0, 100}");
    }

    @Test
    @DisplayName("行数和列数不相等")
    void nonSquare() {
        int[][] wide = {{2, 0, 1, 5}, {3, 3, 0, 1}};
        assertArrayEquals(new int[]{5, 3, 1, 6}, Solution.attemptsPerRoute(wide),
                "2 位会员、4 条线路 {{2, 0, 1, 5}, {3, 3, 0, 1}} 应该返回 {5, 3, 1, 6}（结果长度是列数 4）");
        int[][] tall = {{1, 2}, {3, 4}, {5, 6}, {7, 8}};
        assertArrayEquals(new int[]{16, 20}, Solution.attemptsPerRoute(tall),
                "4 位会员、2 条线路 {{1, 2}, {3, 4}, {5, 6}, {7, 8}} 应该返回 {16, 20}（结果长度是列数 2）");
    }

    @Test
    @DisplayName("一位会员、一条线路、一格")
    void smallShapes() {
        assertArrayEquals(new int[]{9}, Solution.attemptsPerRoute(new int[][]{{9}}),
                "只有一格 {{9}}，应该返回 {9}");
        assertArrayEquals(new int[]{4, 0, 7}, Solution.attemptsPerRoute(new int[][]{{4, 0, 7}}),
                "只有一位会员 {{4, 0, 7}}，应该返回 {4, 0, 7}");
        assertArrayEquals(new int[]{13}, Solution.attemptsPerRoute(new int[][]{{5}, {2}, {6}}),
                "只有一条线路 {{5}, {2}, {6}}，应该返回 {13}");
    }

    @Test
    @DisplayName("空表返回空数组，且不修改传入的表")
    void emptyAndUnchanged() {
        assertArrayEquals(new int[0], Solution.attemptsPerRoute(new int[0][0]),
                "attemptsPerRoute(new int[0][0]) 应该返回长度为 0 的数组，不能抛出异常");
        int[][] attempts = {{1, 2}, {3, 4}};
        Solution.attemptsPerRoute(attempts);
        assertArrayEquals(new int[][]{{1, 2}, {3, 4}}, attempts,
                "调用之后，传入的表应该保持 {{1, 2}, {3, 4}} 不变");
    }
}
