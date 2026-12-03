import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：W..W.W 浇了 3 天")
    void example() {
        assertEquals(3, Solution.countWateredDays("W..W.W"),
                "countWateredDays(\"W..W.W\") 应该返回 3");
    }

    @Test
    @DisplayName("其他记录（示例之外的数据）")
    void otherLogs() {
        assertEquals(0, Solution.countWateredDays("....."),
                "countWateredDays(\".....\") 应该返回 0（一天都没浇）");
        assertEquals(4, Solution.countWateredDays(".WW.W..W."),
                "countWateredDays(\".WW.W..W.\") 应该返回 4");
        assertEquals(1, Solution.countWateredDays(".W"),
                "countWateredDays(\".W\") 应该返回 1");
    }

    @Test
    @DisplayName("大小写混合：W 和 w 都算")
    void mixedCase() {
        assertEquals(2, Solution.countWateredDays("..w.W.."),
                "countWateredDays(\"..w.W..\") 应该返回 2");
        assertEquals(5, Solution.countWateredDays("wWwWw"),
                "countWateredDays(\"wWwWw\") 应该返回 5");
        assertEquals(3, Solution.countWateredDays("w...w...w"),
                "countWateredDays(\"w...w...w\") 应该返回 3（只有小写也要数）");
    }

    @Test
    @DisplayName("第一天和最后一天也要数到")
    void firstAndLastDay() {
        assertEquals(2, Solution.countWateredDays("W......w"),
                "countWateredDays(\"W......w\") 应该返回 2（下标 0 和最后一个都是浇水日）");
        assertEquals(1, Solution.countWateredDays("W"),
                "countWateredDays(\"W\") 应该返回 1（只有一天）");
        assertEquals(1, Solution.countWateredDays("...w"),
                "countWateredDays(\"...w\") 应该返回 1（最后一天浇了水）");
    }

    @Test
    @DisplayName("空字符串和 null 返回 0")
    void emptyOrNull() {
        assertEquals(0, Solution.countWateredDays(""),
                "countWateredDays(\"\") 应该返回 0");
        assertEquals(0, Solution.countWateredDays(null),
                "countWateredDays(null) 应该返回 0，不能抛出异常");
    }
}
