import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：{-3, 2, -8, 0, 5}")
    void example() {
        int[] temps = {-3, 2, -8, 0, 5};
        Solution.warmestFirst(temps);
        assertArrayEquals(new int[]{5, 2, 0, -3, -8}, temps,
                "{-3, 2, -8, 0, 5} 从高到低应该是 {5, 2, 0, -3, -8}");

        int[] second = {1, -1, 1};
        Solution.warmestFirst(second);
        assertArrayEquals(new int[]{1, 1, -1}, second, "{1, -1, 1} 从高到低应该是 {1, 1, -1}");
    }

    @Test
    @DisplayName("另一周的气温（示例之外的数据）")
    void otherWeek() {
        int[] temps = {4, 11, 7, 2, 9, 6, 3};
        Solution.warmestFirst(temps);
        assertArrayEquals(new int[]{11, 9, 7, 6, 4, 3, 2}, temps,
                "{4, 11, 7, 2, 9, 6, 3} 从高到低应该是 {11, 9, 7, 6, 4, 3, 2}");

        int[] two = {-5, 3};
        Solution.warmestFirst(two);
        assertArrayEquals(new int[]{3, -5}, two, "{-5, 3} 从高到低应该是 {3, -5}");
    }

    @Test
    @DisplayName("全是零下的气温，含上下限 -40 和 40")
    void negatives() {
        int[] cold = {-12, -1, -40, -7, -25};
        Solution.warmestFirst(cold);
        assertArrayEquals(new int[]{-1, -7, -12, -25, -40}, cold,
                "{-12, -1, -40, -7, -25} 从高到低应该是 {-1, -7, -12, -25, -40}（-1 最暖和）");

        int[] extremes = {-40, 0, 40};
        Solution.warmestFirst(extremes);
        assertArrayEquals(new int[]{40, 0, -40}, extremes, "{-40, 0, 40} 从高到低应该是 {40, 0, -40}");
    }

    @Test
    @DisplayName("已经从高到低 / 正好从低到高")
    void alreadySortedAndReversed() {
        int[] sorted = {8, 6, 1, -2, -9};
        Solution.warmestFirst(sorted);
        assertArrayEquals(new int[]{8, 6, 1, -2, -9}, sorted, "已经从高到低排好的数组应该保持不变");

        int[] ascending = {-6, -4, 0, 3, 10, 15};
        Solution.warmestFirst(ascending);
        assertArrayEquals(new int[]{15, 10, 3, 0, -4, -6}, ascending,
                "{-6, -4, 0, 3, 10, 15} 从高到低应该是 {15, 10, 3, 0, -4, -6}");
    }

    @Test
    @DisplayName("有好几天气温相同")
    void duplicates() {
        int[] temps = {0, -2, 5, 0, -2, 5, 0};
        Solution.warmestFirst(temps);
        assertArrayEquals(new int[]{5, 5, 0, 0, 0, -2, -2}, temps,
                "{0, -2, 5, 0, -2, 5, 0} 从高到低应该是 {5, 5, 0, 0, 0, -2, -2}");

        int[] same = {-3, -3, -3, -3};
        Solution.warmestFirst(same);
        assertArrayEquals(new int[]{-3, -3, -3, -3}, same, "气温全部相同时数组应该保持不变");
    }

    @Test
    @DisplayName("空数组和只有一天")
    void emptyAndSingle() {
        int[] empty = {};
        Solution.warmestFirst(empty);
        assertArrayEquals(new int[]{}, empty, "空数组应该保持为空，不能抛出异常");

        int[] single = {-17};
        Solution.warmestFirst(single);
        assertArrayEquals(new int[]{-17}, single, "只有一天时数组应该保持 {-17}");
    }
}
