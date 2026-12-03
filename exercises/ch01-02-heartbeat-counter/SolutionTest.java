import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：心率 60，1 年")
    void oneYear() {
        assertEquals(31_536_000L, Solution.lifetimeBeats(60, 1),
                "lifetimeBeats(60, 1) 应该返回 31536000");
    }

    @Test
    @DisplayName("心率 45，33 年（示例之外的数据）")
    void slowHeart() {
        assertEquals(780_516_000L, Solution.lifetimeBeats(45, 33),
                "lifetimeBeats(45, 33) 应该返回 780516000");
    }

    @Test
    @DisplayName("0 年")
    void zeroYears() {
        assertEquals(0L, Solution.lifetimeBeats(72, 0), "lifetimeBeats(72, 0) 应该返回 0");
    }

    @Test
    @DisplayName("题目示例：心率 70，80 年（超过 int 范围）")
    void example() {
        assertEquals(2_943_360_000L, Solution.lifetimeBeats(70, 80),
                "lifetimeBeats(70, 80) 应该返回 2943360000，结果是负数或偏小说明发生了溢出");
    }

    @Test
    @DisplayName("心率 100，50 年（超过 int 范围，示例之外的数据）")
    void overInt() {
        assertEquals(2_628_000_000L, Solution.lifetimeBeats(100, 50),
                "lifetimeBeats(100, 50) 应该返回 2628000000，结果是负数或偏小说明发生了溢出");
    }

    @Test
    @DisplayName("最大输入：心率 200，120 年")
    void maximum() {
        assertEquals(12_614_400_000L, Solution.lifetimeBeats(200, 120),
                "lifetimeBeats(200, 120) 应该返回 12614400000");
    }
}
