import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：4 排，第 1 排 10 个，每排多 2 个")
    void example() {
        assertEquals(52, Solution.totalSeats(4, 10, 2), "totalSeats(4, 10, 2) 应该返回 52（10 + 12 + 14 + 16）");
    }

    @Test
    @DisplayName("另一座剧场（示例之外的数据）")
    void otherTheater() {
        assertEquals(70, Solution.totalSeats(5, 8, 3), "totalSeats(5, 8, 3) 应该返回 70（8 + 11 + 14 + 17 + 20）");
        assertEquals(25, Solution.totalSeats(2, 12, 1), "totalSeats(2, 12, 1) 应该返回 25（12 + 13），是不是多算或少算了一排？");
    }

    @Test
    @DisplayName("只有 1 排")
    void oneRow() {
        assertEquals(30, Solution.totalSeats(1, 30, 5), "totalSeats(1, 30, 5) 应该返回 30，第 1 排不加 extra");
        assertEquals(1, Solution.totalSeats(1, 1, 10), "totalSeats(1, 1, 10) 应该返回 1");
    }

    @Test
    @DisplayName("0 排：循环一次也不执行")
    void zeroRows() {
        assertEquals(0, Solution.totalSeats(0, 10, 2), "totalSeats(0, 10, 2) 应该返回 0");
        assertEquals(0, Solution.totalSeats(0, 100, 10), "totalSeats(0, 100, 10) 应该返回 0");
    }

    @Test
    @DisplayName("每排不加座，以及最大的剧场")
    void noExtraAndMax() {
        assertEquals(72, Solution.totalSeats(6, 12, 0), "totalSeats(6, 12, 0) 应该返回 72（每排都是 12 个）");
        assertEquals(17250, Solution.totalSeats(50, 100, 10), "totalSeats(50, 100, 10) 应该返回 17250");
    }
}
