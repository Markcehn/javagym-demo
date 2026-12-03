import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：60 × 30 × 40 的容积")
    void volumeExample() {
        assertEquals(72000, Solution.volumeCm3(60, 30, 40),
                "volumeCm3(60, 30, 40) 应该返回 72000");
    }

    @Test
    @DisplayName("120 × 45 × 50 的容积（示例之外的数据）")
    void volumeOther() {
        assertEquals(270000, Solution.volumeCm3(120, 45, 50),
                "volumeCm3(120, 45, 50) 应该返回 270000");
    }

    @Test
    @DisplayName("题目示例：60 × 30 × 40 能装 72 升")
    void litersExample() {
        assertEquals(72, Solution.liters(60, 30, 40),
                "liters(60, 30, 40) 应该返回 72");
    }

    @Test
    @DisplayName("不足 1 升的部分舍去")
    void litersRoundDown() {
        assertEquals(7, Solution.liters(25, 15, 20),
                "liters(25, 15, 20) 应该返回 7（7500 立方厘米）");
        assertEquals(31, Solution.liters(35, 30, 30),
                "liters(35, 30, 30) 应该返回 31（31500 立方厘米）");
    }

    @Test
    @DisplayName("容积不到 1000 立方厘米时返回 0 升")
    void litersTiny() {
        assertEquals(0, Solution.liters(9, 10, 11),
                "liters(9, 10, 11) 应该返回 0（990 立方厘米）");
    }

    @Test
    @DisplayName("有一条边是 0")
    void zeroEdge() {
        assertEquals(0, Solution.volumeCm3(50, 0, 30), "volumeCm3(50, 0, 30) 应该返回 0");
        assertEquals(0, Solution.liters(50, 0, 30), "liters(50, 0, 30) 应该返回 0");
    }

    @Test
    @DisplayName("三条边都取最大值 1000")
    void maximum() {
        assertEquals(1000000000, Solution.volumeCm3(1000, 1000, 1000),
                "volumeCm3(1000, 1000, 1000) 应该返回 1000000000");
        assertEquals(1000000, Solution.liters(1000, 1000, 1000),
                "liters(1000, 1000, 1000) 应该返回 1000000");
    }
}
