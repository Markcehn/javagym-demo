import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：各等级的普通值")
    void examples() {
        assertEquals("小雨", Solution.rainLevel(6), "rainLevel(6) 应该返回 \"小雨\"");
        assertEquals("大雨", Solution.rainLevel(30), "rainLevel(30) 应该返回 \"大雨\"");
        assertEquals("暴雨", Solution.rainLevel(120), "rainLevel(120) 应该返回 \"暴雨\"");
    }

    @Test
    @DisplayName("示例之外的中雨")
    void moderateMiddle() {
        assertEquals("中雨", Solution.rainLevel(17), "rainLevel(17) 应该返回 \"中雨\"");
    }

    @Test
    @DisplayName("0 毫米是无雨，1 毫米就是小雨")
    void zeroAndOne() {
        assertEquals("无雨", Solution.rainLevel(0), "rainLevel(0) 应该返回 \"无雨\"");
        assertEquals("小雨", Solution.rainLevel(1), "rainLevel(1) 应该返回 \"小雨\"");
    }

    @Test
    @DisplayName("分界 9 / 10：小雨和中雨")
    void boundaryTen() {
        assertEquals("小雨", Solution.rainLevel(9), "rainLevel(9) 应该返回 \"小雨\"");
        assertEquals("中雨", Solution.rainLevel(10), "rainLevel(10) 正好 10 毫米，应该返回 \"中雨\"");
    }

    @Test
    @DisplayName("分界 24 / 25：中雨和大雨")
    void boundaryTwentyFive() {
        assertEquals("中雨", Solution.rainLevel(24), "rainLevel(24) 应该返回 \"中雨\"");
        assertEquals("大雨", Solution.rainLevel(25), "rainLevel(25) 正好 25 毫米，应该返回 \"大雨\"");
    }

    @Test
    @DisplayName("分界 49 / 50 与最大值 500")
    void boundaryFiftyAndMax() {
        assertEquals("大雨", Solution.rainLevel(49), "rainLevel(49) 应该返回 \"大雨\"");
        assertEquals("暴雨", Solution.rainLevel(50), "rainLevel(50) 正好 50 毫米，应该返回 \"暴雨\"");
        assertEquals("暴雨", Solution.rainLevel(500), "rainLevel(500) 应该返回 \"暴雨\"");
    }
}
