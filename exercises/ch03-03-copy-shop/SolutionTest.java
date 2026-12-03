import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static final double DELTA = 1e-6;

    @Test
    @DisplayName("一个参数：打印 1 份")
    void oneCopy() {
        assertEquals(240, Solution.cost(12), "cost(12) 应该返回 240");
        assertEquals(1000, Solution.cost(50), "cost(50) 应该返回 1000");
    }

    @Test
    @DisplayName("两个参数：打印多份")
    void manyCopies() {
        assertEquals(720, Solution.cost(12, 3), "cost(12, 3) 应该返回 720");
        assertEquals(7000, Solution.cost(7, 50), "cost(7, 50) 应该返回 7000");
    }

    @Test
    @DisplayName("三个参数：打折后的价钱")
    void discounted() {
        assertEquals(576.0, Solution.cost(12, 3, 0.8), DELTA, "cost(12, 3, 0.8) 应该返回 576.0");
        assertEquals(250.0, Solution.cost(25, 2, 0.25), DELTA, "cost(25, 2, 0.25) 应该返回 250.0");
    }

    @Test
    @DisplayName("折扣率 1.0 等于原价，0.0 等于免费")
    void rateEndpoints() {
        assertEquals(720.0, Solution.cost(12, 3, 1.0), DELTA, "cost(12, 3, 1.0) 应该返回 720.0");
        assertEquals(0.0, Solution.cost(12, 3, 0.0), DELTA, "cost(12, 3, 0.0) 应该返回 0.0");
    }

    @Test
    @DisplayName("页数或份数为 0")
    void zero() {
        assertEquals(0, Solution.cost(0), "cost(0) 应该返回 0");
        assertEquals(0, Solution.cost(30, 0), "cost(30, 0) 应该返回 0");
        assertEquals(0.0, Solution.cost(0, 10, 0.9), DELTA, "cost(0, 10, 0.9) 应该返回 0.0");
    }

    @Test
    @DisplayName("页数和份数都取最大值")
    void maximum() {
        assertEquals(20000, Solution.cost(1000), "cost(1000) 应该返回 20000");
        assertEquals(10000000, Solution.cost(1000, 500), "cost(1000, 500) 应该返回 10000000");
        assertEquals(9000000.0, Solution.cost(1000, 500, 0.9), DELTA,
                "cost(1000, 500, 0.9) 应该返回 9000000.0");
    }
}
