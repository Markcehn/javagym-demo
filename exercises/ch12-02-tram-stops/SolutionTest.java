import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：从 L 坐到 R 是 3 站")
    void example() {
        assertEquals(3, Solution.stopsBetween("PLOFRZ", 'L', 'R'),
                "stopsBetween(\"PLOFRZ\", 'L', 'R') 应该返回 3");
    }

    @Test
    @DisplayName("其他线路（示例之外的数据）")
    void otherRides() {
        assertEquals(1, Solution.stopsBetween("KDTMW", 'D', 'T'),
                "stopsBetween(\"KDTMW\", 'D', 'T') 应该返回 1（相邻两站）");
        assertEquals(5, Solution.stopsBetween("AGBNESHQ", 'G', 'H'),
                "stopsBetween(\"AGBNESHQ\", 'G', 'H') 应该返回 5");
    }

    @Test
    @DisplayName("第一站上车、最后一站下车")
    void firstAndLastStop() {
        assertEquals(5, Solution.stopsBetween("PLOFRZ", 'P', 'Z'),
                "stopsBetween(\"PLOFRZ\", 'P', 'Z') 应该返回 5（P 在下标 0，也算找到）");
        assertEquals(2, Solution.stopsBetween("KDTMW", 'K', 'T'),
                "stopsBetween(\"KDTMW\", 'K', 'T') 应该返回 2（从第一站上车）");
        assertEquals(1, Solution.stopsBetween("KDTMW", 'M', 'W'),
                "stopsBetween(\"KDTMW\", 'M', 'W') 应该返回 1（在最后一站下车）");
    }

    @Test
    @DisplayName("同一站返回 0，往回坐返回 -1")
    void sameStopOrBackwards() {
        assertEquals(0, Solution.stopsBetween("PLOFRZ", 'F', 'F'),
                "stopsBetween(\"PLOFRZ\", 'F', 'F') 应该返回 0");
        assertEquals(0, Solution.stopsBetween("PLOFRZ", 'P', 'P'),
                "stopsBetween(\"PLOFRZ\", 'P', 'P') 应该返回 0（第一站到第一站）");
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'R', 'L'),
                "stopsBetween(\"PLOFRZ\", 'R', 'L') 应该返回 -1（电车坐不回去）");
        assertEquals(-1, Solution.stopsBetween("KDTMW", 'W', 'K'),
                "stopsBetween(\"KDTMW\", 'W', 'K') 应该返回 -1（从终点坐回起点不行）");
    }

    @Test
    @DisplayName("站不在线路上：返回 -1")
    void stopNotOnRoute() {
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'L', 'X'),
                "stopsBetween(\"PLOFRZ\", 'L', 'X') 应该返回 -1（X 不在线路上）");
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'X', 'L'),
                "stopsBetween(\"PLOFRZ\", 'X', 'L') 应该返回 -1（X 不在线路上）");
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'X', 'Y'),
                "stopsBetween(\"PLOFRZ\", 'X', 'Y') 应该返回 -1（两站都不在线路上）");
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'l', 'R'),
                "stopsBetween(\"PLOFRZ\", 'l', 'R') 应该返回 -1（小写 l 不是 L）");
        assertEquals(-1, Solution.stopsBetween("PLOFRZ", 'P', 'z'),
                "stopsBetween(\"PLOFRZ\", 'P', 'z') 应该返回 -1（小写 z 不是 Z）");
        assertEquals(-1, Solution.stopsBetween("", 'A', 'B'),
                "stopsBetween(\"\", 'A', 'B') 应该返回 -1（空线路）");
    }
}
