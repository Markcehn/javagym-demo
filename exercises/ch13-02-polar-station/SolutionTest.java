import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：第 1 天最暖")
    void example() {
        int[] temps = {-12, 3, -5, 1};
        assertEquals(1, Solution.warmestDay(temps),
                "warmestDay({-12, 3, -5, 1}) 应该返回 1");
    }

    @Test
    @DisplayName("其他记录（示例之外的数据）")
    void otherReadings() {
        int[] temps = {-40, -2, 7, -9, 6, 12, -1, 0};
        assertEquals(5, Solution.warmestDay(temps),
                "{-40, -2, 7, -9, 6, 12, -1, 0} 中最暖的是 12（下标 5），应该返回 5");
        int[] mixed = {0, -3, 0, -8};
        assertEquals(0, Solution.warmestDay(mixed),
                "{0, -3, 0, -8} 中最高温 0 最早出现在下标 0，应该返回 0");
    }

    @Test
    @DisplayName("最暖的是第一天或最后一天")
    void firstAndLast() {
        int[] first = {15, -20, 4, 14};
        assertEquals(0, Solution.warmestDay(first),
                "{15, -20, 4, 14} 中第一天最暖，应该返回 0");
        int[] last = {-6, -7, 2, 9};
        assertEquals(3, Solution.warmestDay(last),
                "{-6, -7, 2, 9} 中最后一天最暖，应该返回 3（循环要查到最后一个元素）");
    }

    @Test
    @DisplayName("全是零下温度")
    void allNegative() {
        int[] temps = {-31, -18, -24};
        assertEquals(1, Solution.warmestDay(temps),
                "{-31, -18, -24} 中最暖的是 -18（下标 1），应该返回 1——起点不能假设成 0 度");
        int[] deep = {-70, -55, -61, -42, -58};
        assertEquals(3, Solution.warmestDay(deep),
                "{-70, -55, -61, -42, -58} 中最暖的是 -42（下标 3），应该返回 3");
    }

    @Test
    @DisplayName("最高温出现多次、只有一天")
    void tiesAndSingle() {
        int[] ties = {-5, 8, 3, 8, 8};
        assertEquals(1, Solution.warmestDay(ties),
                "{-5, 8, 3, 8, 8} 中 8 最早出现在下标 1，应该返回 1（遇到相同温度不要换）");
        int[] coldTies = {-25, -9, -9};
        assertEquals(1, Solution.warmestDay(coldTies),
                "{-25, -9, -9} 中 -9 最早出现在下标 1，应该返回 1");
        assertEquals(0, Solution.warmestDay(new int[]{-33}),
                "只有一天的记录，应该返回 0");
    }
}
