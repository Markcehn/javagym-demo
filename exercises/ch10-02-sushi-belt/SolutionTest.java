import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：4 盘寿司转动一次")
    void example() {
        int[] belt = {11, 25, 37, 42};
        Solution.tick(belt);
        assertArrayEquals(new int[]{25, 37, 42, 11}, belt,
                "{11, 25, 37, 42} 转动一次后应该变成 {25, 37, 42, 11}");
    }

    @Test
    @DisplayName("其他传送带（示例之外的数据），连续转动")
    void otherBelt() {
        int[] belt = {5, 0, 9, 9, 2, 7};
        Solution.tick(belt);
        assertArrayEquals(new int[]{0, 9, 9, 2, 7, 5}, belt,
                "{5, 0, 9, 9, 2, 7} 转动一次后应该变成 {0, 9, 9, 2, 7, 5}");
        Solution.tick(belt);
        assertArrayEquals(new int[]{9, 9, 2, 7, 5, 0}, belt,
                "再转动一次后应该变成 {9, 9, 2, 7, 5, 0}");
    }

    @Test
    @DisplayName("只有两盘：交换位置")
    void twoPlates() {
        int[] belt = {8, 3};
        Solution.tick(belt);
        assertArrayEquals(new int[]{3, 8}, belt, "{8, 3} 转动一次后应该变成 {3, 8}");
    }

    @Test
    @DisplayName("负数编号的季节限定菜品")
    void negativeCodes() {
        int[] belt = {-1000, 14, -3};
        Solution.tick(belt);
        assertArrayEquals(new int[]{14, -3, -1000}, belt,
                "{-1000, 14, -3} 转动一次后应该变成 {14, -3, -1000}");
    }

    @Test
    @DisplayName("空传送带：不报错，仍然是空的")
    void emptyBelt() {
        int[] belt = {};
        assertDoesNotThrow(() -> Solution.tick(belt), "空数组时 tick 不能抛出异常");
        assertArrayEquals(new int[]{}, belt, "空数组转动后仍然是空数组");
    }

    @Test
    @DisplayName("只有一盘：保持不变")
    void singlePlate() {
        int[] belt = {-6};
        assertDoesNotThrow(() -> Solution.tick(belt), "只有一个元素时 tick 不能抛出异常");
        assertArrayEquals(new int[]{-6}, belt, "{-6} 转动后应该还是 {-6}");
    }
}
