import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：135、9190、7777")
    void example() {
        assertEquals(4, Solution.fingerTravel(135), "fingerTravel(135) 应该返回 4（2 + 2）");
        assertEquals(25, Solution.fingerTravel(9190), "fingerTravel(9190) 应该返回 25（8 + 8 + 9），距离要取正数");
        assertEquals(0, Solution.fingerTravel(7777), "fingerTravel(7777) 应该返回 0");
    }

    @Test
    @DisplayName("其他旋律（示例之外的数据）")
    void otherMelodies() {
        assertEquals(1, Solution.fingerTravel(45), "fingerTravel(45) 应该返回 1，两位数只有一对相邻键");
        assertEquals(16, Solution.fingerTravel(28462), "fingerTravel(28462) 应该返回 16（6 + 4 + 2 + 4）");
    }

    @Test
    @DisplayName("只有一个键：返回 0")
    void singleKey() {
        assertEquals(0, Solution.fingerTravel(5), "fingerTravel(5) 应该返回 0");
        assertEquals(0, Solution.fingerTravel(0), "fingerTravel(0) 应该返回 0");
        assertEquals(0, Solution.fingerTravel(9), "fingerTravel(9) 应该返回 0");
    }

    @Test
    @DisplayName("中间或末尾有 0 号键")
    void zerosInside() {
        assertEquals(1, Solution.fingerTravel(1000000), "fingerTravel(1000000) 应该返回 1");
        assertEquals(1, Solution.fingerTravel(10), "fingerTravel(10) 应该返回 1");
        assertEquals(18, Solution.fingerTravel(909), "fingerTravel(909) 应该返回 18（9 + 9）");
    }

    @Test
    @DisplayName("int 最大值 2147483647")
    void maxValue() {
        assertEquals(27, Solution.fingerTravel(Integer.MAX_VALUE), "fingerTravel(2147483647) 应该返回 27");
    }
}
