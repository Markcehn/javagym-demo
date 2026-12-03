import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：2 个 1 元、1 个 5 角、3 个 1 角")
    void example() {
        assertEquals(28, Solution.totalJiao(2, 1, 3), "totalJiao(2, 1, 3) 应该返回 28");
    }

    @Test
    @DisplayName("空存钱罐")
    void empty() {
        assertEquals(0, Solution.totalJiao(0, 0, 0), "totalJiao(0, 0, 0) 应该返回 0");
    }

    @Test
    @DisplayName("只有 1 角硬币")
    void onlyYiJiao() {
        assertEquals(7, Solution.totalJiao(0, 0, 7), "totalJiao(0, 0, 7) 应该返回 7");
    }

    @Test
    @DisplayName("三种硬币混合（示例之外的数据）")
    void mixed() {
        assertEquals(77, Solution.totalJiao(5, 3, 12), "totalJiao(5, 3, 12) 应该返回 77");
    }

    @Test
    @DisplayName("每种硬币都取最大个数 100000")
    void maximum() {
        assertEquals(1_600_000, Solution.totalJiao(100_000, 100_000, 100_000),
                "totalJiao(100000, 100000, 100000) 应该返回 1600000");
    }
}
