import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：数出一致的格子")
    void example() {
        Integer[] ledger = {12, 5, null, 40};
        Integer[] counted = {12, 6, 3, 40};
        assertEquals(2, Solution.countMatches(ledger, counted),
                "countMatches({12, 5, null, 40}, {12, 6, 3, 40}) 应该返回 2");
    }

    @Test
    @DisplayName("大于 127 的数量：要比较值，不能用 ==")
    void largeValues() {
        Integer[] ledger = {200, 1500};
        Integer[] counted = {200, 1500};
        assertEquals(2, Solution.countMatches(ledger, counted),
                "countMatches({200, 1500}, {200, 1500}) 应该返回 2；如果得到 0，检查是不是用了 == 比较 Integer");
        Integer[] a = {128, 10000, 9999};
        Integer[] b = {128, 10000, 9998};
        assertEquals(2, Solution.countMatches(a, b),
                "countMatches({128, 10000, 9999}, {128, 10000, 9998}) 应该返回 2");
    }

    @Test
    @DisplayName("大小数字混在一起（示例之外的数据）")
    void mixedValues() {
        Integer[] ledger = {7, 127, 128, 300, 64, 2048};
        Integer[] counted = {7, 127, 128, 301, 46, 2048};
        assertEquals(4, Solution.countMatches(ledger, counted),
                "countMatches({7, 127, 128, 300, 64, 2048}, {7, 127, 128, 301, 46, 2048}) 应该返回 4");
    }

    @Test
    @DisplayName("null 的格子不算一致，也不能抛出异常")
    void nullSlots() {
        assertEquals(0, Solution.countMatches(new Integer[]{null, 8}, new Integer[]{null, 9}),
                "countMatches({null, 8}, {null, 9}) 应该返回 0：两边都是 null 不算一致");
        assertEquals(1, Solution.countMatches(new Integer[]{500, null, 3}, new Integer[]{null, 500, 3}),
                "countMatches({500, null, 3}, {null, 500, 3}) 应该返回 1：只有最后一格两边都有数字且相同");
        assertEquals(0, Solution.countMatches(new Integer[3], new Integer[3]),
                "两个全是 null 的数组应该返回 0");
    }

    @Test
    @DisplayName("数量为 0 的格子，以及空数组")
    void zeroAndEmpty() {
        assertEquals(1, Solution.countMatches(new Integer[]{0, 0}, new Integer[]{0, null}),
                "countMatches({0, 0}, {0, null}) 应该返回 1：两边都是 0 算一致");
        assertEquals(0, Solution.countMatches(new Integer[]{}, new Integer[]{}),
                "countMatches({}, {}) 应该返回 0");
    }
}
