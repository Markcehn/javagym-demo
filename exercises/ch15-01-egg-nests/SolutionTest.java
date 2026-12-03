import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：两排鸡窝共 11 个蛋")
    void example() {
        int[][] nests = {{2, 0, 3}, {1, 4, 1}};
        assertEquals(11, Solution.totalEggs(nests),
                "totalEggs({{2, 0, 3}, {1, 4, 1}}) 应该返回 11");
    }

    @Test
    @DisplayName("另一个鸡舍（示例之外的数据）")
    void otherFarm() {
        int[][] nests = {{9, 8, 7, 6}, {0, 0, 0, 0}, {1, 2, 3, 4}};
        assertEquals(40, Solution.totalEggs(nests),
                "totalEggs({{9, 8, 7, 6}, {0, 0, 0, 0}, {1, 2, 3, 4}}) 应该返回 40");
        int[][] empty = {{0, 0}, {0, 0}};
        assertEquals(0, Solution.totalEggs(empty),
                "所有鸡窝都没有蛋，应该返回 0");
    }

    @Test
    @DisplayName("一个鸡窝、一排、一列")
    void smallShapes() {
        assertEquals(7, Solution.totalEggs(new int[][]{{7}}),
                "只有一个鸡窝 {{7}}，应该返回 7");
        assertEquals(15, Solution.totalEggs(new int[][]{{3, 1, 4, 1, 5, 1}}),
                "只有一排 {{3, 1, 4, 1, 5, 1}}，应该返回 15");
        assertEquals(14, Solution.totalEggs(new int[][]{{2}, {7}, {1}, {4}}),
                "每排只有一个鸡窝 {{2}, {7}, {1}, {4}}，应该返回 14（排数要用 nests.length）");
    }

    @Test
    @DisplayName("每排鸡窝数量不同")
    void unevenRows() {
        int[][] nests = {{5}, {2, 2}, {0, 1, 3}};
        assertEquals(13, Solution.totalEggs(nests),
                "totalEggs({{5}, {2, 2}, {0, 1, 3}}) 应该返回 13");
        int[][] longFirst = {{1, 1, 1, 1}, {6}, {2, 3}};
        assertEquals(15, Solution.totalEggs(longFirst),
                "第 0 排最长时 {{1, 1, 1, 1}, {6}, {2, 3}} 应该返回 15（每排要用自己的长度）");
    }

    @Test
    @DisplayName("没有鸡窝（空数组）")
    void emptyCoop() {
        assertEquals(0, Solution.totalEggs(new int[0][0]),
                "totalEggs(new int[0][0]) 应该返回 0，不能抛出异常");
    }
}
