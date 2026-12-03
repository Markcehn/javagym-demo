import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：15 元，收 20、花 12、收 5")
    void example() {
        assertEquals(28, Solution.finalBalance(15, new int[]{20, -12, 5}),
                "finalBalance(15, {20, -12, 5}) 应该返回 28");
    }

    @Test
    @DisplayName("其他流水（示例之外的数据，含最后一笔）")
    void otherRecords() {
        assertEquals(107, Solution.finalBalance(0, new int[]{50, -3, 0, -40, 100}),
                "finalBalance(0, {50, -3, 0, -40, 100}) 应该返回 107，最后一笔 100 别漏掉");
        assertEquals(1, Solution.finalBalance(-6, new int[]{2, 2, 3}),
                "finalBalance(-6, {2, 2, 3}) 应该返回 1");
    }

    @Test
    @DisplayName("全是花钱，余额变成负数")
    void negativeChanges() {
        assertEquals(-3, Solution.finalBalance(10, new int[]{-4, -9}),
                "finalBalance(10, {-4, -9}) 应该返回 -3");
        assertEquals(-2500, Solution.finalBalance(-1000, new int[]{-500, -1000}),
                "finalBalance(-1000, {-500, -1000}) 应该返回 -2500");
    }

    @Test
    @DisplayName("只有一笔记录")
    void singleRecord() {
        assertEquals(12, Solution.finalBalance(20, new int[]{-8}),
                "finalBalance(20, {-8}) 应该返回 12");
    }

    @Test
    @DisplayName("空数组：没有任何记录")
    void emptyRecords() {
        assertEquals(30, Solution.finalBalance(30, new int[]{}),
                "finalBalance(30, {}) 应该返回 30");
        assertEquals(-7, Solution.finalBalance(-7, new int[0]),
                "finalBalance(-7, {}) 应该返回 -7");
    }
}
