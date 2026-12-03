import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：跳过 null，求平均")
    void example() {
        assertEquals(17, Solution.averageBirds(new Integer[]{12, null, 30, 9, null}),
                "averageBirds({12, null, 30, 9, null}) 应该返回 17，即 (12 + 30 + 9) / 3");
    }

    @Test
    @DisplayName("鸟数大于 127（示例之外的数据）")
    void largeCounts() {
        assertEquals(476, Solution.averageBirds(new Integer[]{300, 1000, null, 129}),
                "averageBirds({300, 1000, null, 129}) 应该返回 476，即 1429 / 3 向下取整");
        assertEquals(5000, Solution.averageBirds(new Integer[]{null, 5000}),
                "averageBirds({null, 5000}) 只有一天记录，应该返回 5000");
    }

    @Test
    @DisplayName("0 也是一条记录")
    void zeroCounts() {
        assertEquals(2, Solution.averageBirds(new Integer[]{0, null, 0, 6}),
                "averageBirds({0, null, 0, 6}) 应该返回 2：两个 0 也算有记录的天");
        assertEquals(0, Solution.averageBirds(new Integer[]{0, 0, 0}),
                "averageBirds({0, 0, 0}) 有三天记录，平均是 0");
    }

    @Test
    @DisplayName("第一天和最后一天是 null")
    void nullAtEnds() {
        assertEquals(7, Solution.averageBirds(new Integer[]{null, 7, 8, null}),
                "averageBirds({null, 7, 8, null}) 应该返回 7，即 15 / 2 向下取整，不能抛出异常");
        assertEquals(41, Solution.averageBirds(new Integer[]{null, null, 41, null, null}),
                "averageBirds({null, null, 41, null, null}) 应该返回 41");
    }

    @Test
    @DisplayName("空数组、全是 null")
    void noRecords() {
        assertEquals(0, Solution.averageBirds(new Integer[]{}),
                "averageBirds({}) 没有任何记录，应该返回 0");
        assertEquals(0, Solution.averageBirds(new Integer[]{null, null}),
                "averageBirds({null, null}) 没有任何记录，应该返回 0，不能除以 0");
        assertEquals(0, Solution.averageBirds(new Integer[3]),
                "averageBirds(new Integer[3]) 三个空位都是 null，应该返回 0");
    }
}
