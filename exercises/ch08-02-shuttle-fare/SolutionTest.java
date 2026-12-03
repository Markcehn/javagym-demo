import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("从中间站上车：C 和 D")
    void middleStations() {
        assertEquals(5, Solution.fareToTerminal('C'), "fareToTerminal('C') 应该返回 5（4 + 1）");
        assertEquals(1, Solution.fareToTerminal('D'), "fareToTerminal('D') 应该返回 1");
    }

    @Test
    @DisplayName("从前面的站上车：A 和 B，要累加更多段")
    void earlyStations() {
        assertEquals(10, Solution.fareToTerminal('A'), "fareToTerminal('A') 应该返回 10（3 + 2 + 4 + 1）");
        assertEquals(7, Solution.fareToTerminal('B'), "fareToTerminal('B') 应该返回 7（2 + 4 + 1）");
    }

    @Test
    @DisplayName("在终点站 E 上车，票价为 0")
    void terminal() {
        assertEquals(0, Solution.fareToTerminal('E'), "fareToTerminal('E') 应该返回 0");
    }

    @Test
    @DisplayName("小写字母不是站名（区分大小写）")
    void lowercase() {
        assertEquals(-1, Solution.fareToTerminal('a'), "fareToTerminal('a') 应该返回 -1");
        assertEquals(-1, Solution.fareToTerminal('c'), "fareToTerminal('c') 应该返回 -1");
        assertEquals(-1, Solution.fareToTerminal('e'), "fareToTerminal('e') 应该返回 -1");
    }

    @Test
    @DisplayName("其他字符不是站名")
    void otherCharacters() {
        assertEquals(-1, Solution.fareToTerminal('F'), "fareToTerminal('F') 应该返回 -1");
        assertEquals(-1, Solution.fareToTerminal('Z'), "fareToTerminal('Z') 应该返回 -1");
        assertEquals(-1, Solution.fareToTerminal('1'), "fareToTerminal('1') 应该返回 -1");
        assertEquals(-1, Solution.fareToTerminal(' '), "fareToTerminal(' ') 应该返回 -1");
    }
}
