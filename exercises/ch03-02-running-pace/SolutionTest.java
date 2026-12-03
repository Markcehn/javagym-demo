import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("toSeconds：分秒换算成总秒数")
    void toSecondsBasic() {
        assertEquals(1535, Solution.toSeconds(25, 35), "toSeconds(25, 35) 应该返回 1535");
        assertEquals(2759, Solution.toSeconds(45, 59), "toSeconds(45, 59) 应该返回 2759");
        assertEquals(0, Solution.toSeconds(0, 0), "toSeconds(0, 0) 应该返回 0");
    }

    @Test
    @DisplayName("formatTime：秒数是两位数")
    void formatTwoDigits() {
        assertEquals("6:42", Solution.formatTime(402), "formatTime(402) 应该返回 \"6:42\"");
    }

    @Test
    @DisplayName("formatTime：秒数不足两位要补 0")
    void formatPadding() {
        assertEquals("5:07", Solution.formatTime(307), "formatTime(307) 应该返回 \"5:07\"");
        assertEquals("10:00", Solution.formatTime(600), "formatTime(600) 应该返回 \"10:00\"");
        assertEquals("0:09", Solution.formatTime(9), "formatTime(9) 应该返回 \"0:09\"");
    }

    @Test
    @DisplayName("formatTime：0 秒和最大值")
    void formatEdges() {
        assertEquals("0:00", Solution.formatTime(0), "formatTime(0) 应该返回 \"0:00\"");
        assertEquals("600:59", Solution.formatTime(36059), "formatTime(36059) 应该返回 \"600:59\"");
    }

    @Test
    @DisplayName("pace：题目示例 5 公里 25 分 35 秒")
    void paceExample() {
        assertEquals("5:07", Solution.pace(25, 35, 5), "pace(25, 35, 5) 应该返回 \"5:07\"");
    }

    @Test
    @DisplayName("pace：半程马拉松（示例之外的数据）")
    void paceHalfMarathon() {
        // 118 min 30 s = 7110 s, 7110 / 21 = 338 s = 5:38
        assertEquals("5:38", Solution.pace(118, 30, 21), "pace(118, 30, 21) 应该返回 \"5:38\"");
    }

    @Test
    @DisplayName("pace：不足 1 秒的部分舍去")
    void paceRoundDown() {
        assertEquals("3:20", Solution.pace(10, 1, 3), "pace(10, 1, 3) 应该返回 \"3:20\"（601 ÷ 3 舍去余数得 200 秒）");
        assertEquals("4:05", Solution.pace(16, 23, 4), "pace(16, 23, 4) 应该返回 \"4:05\"（983 ÷ 4 舍去余数得 245 秒）");
    }

    @Test
    @DisplayName("pace：只跑 1 公里")
    void paceOneKm() {
        assertEquals("7:03", Solution.pace(7, 3, 1), "pace(7, 3, 1) 应该返回 \"7:03\"");
    }
}
