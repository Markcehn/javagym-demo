import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static final String ID = "20240123";

    @Test
    @DisplayName("题目示例：工作日 10 点预约成功")
    void weekdaySuccess() {
        assertEquals("预约成功", Solution.reserve(ID, 10, false),
                "reserve(\"20240123\", 10, false) 应该返回 \"预约成功\"");
    }

    @Test
    @DisplayName("示例之外：周末 14 点预约成功")
    void weekendSuccess() {
        assertEquals("预约成功", Solution.reserve("31415926", 14, true),
                "reserve(\"31415926\", 14, true) 应该返回 \"预约成功\"");
    }

    @Test
    @DisplayName("学号是 null：返回学号无效，不能抛异常")
    void nullId() {
        assertEquals("学号无效", Solution.reserve(null, 10, false),
                "reserve(null, 10, false) 应该返回 \"学号无效\"");
        assertEquals("学号无效", Solution.reserve(null, 3, true),
                "reserve(null, 3, true) 应该返回 \"学号无效\"（学号优先于时间）");
    }

    @Test
    @DisplayName("学号长度不是 8：空字符串、7 位、9 位")
    void wrongLength() {
        assertEquals("学号无效", Solution.reserve("", 10, false),
                "空字符串学号应该返回 \"学号无效\"");
        assertEquals("学号无效", Solution.reserve("2024012", 10, false),
                "7 位学号应该返回 \"学号无效\"");
        assertEquals("学号无效", Solution.reserve("202401234", 10, false),
                "9 位学号应该返回 \"学号无效\"");
    }

    @Test
    @DisplayName("学号无效且时间也不对：仍然返回学号无效")
    void invalidIdBeatsTime() {
        assertEquals("学号无效", Solution.reserve("abc", 23, true),
                "reserve(\"abc\", 23, true) 应该返回 \"学号无效\"");
    }

    @Test
    @DisplayName("工作日边界：7 / 8 点、21 / 22 点")
    void weekdayBoundaries() {
        assertEquals("不在开放时间", Solution.reserve(ID, 7, false), "工作日 7 点还没开门");
        assertEquals("预约成功", Solution.reserve(ID, 8, false), "工作日 8 点可以预约");
        assertEquals("预约成功", Solution.reserve(ID, 21, false), "工作日 21 点可以预约");
        assertEquals("不在开放时间", Solution.reserve(ID, 22, false), "工作日 22 点已闭馆");
    }

    @Test
    @DisplayName("周末边界：8 / 9 点、17 / 18 点")
    void weekendBoundaries() {
        assertEquals("不在开放时间", Solution.reserve(ID, 8, true), "周末 8 点还没开门");
        assertEquals("预约成功", Solution.reserve(ID, 9, true), "周末 9 点可以预约");
        assertEquals("预约成功", Solution.reserve(ID, 17, true), "周末 17 点可以预约");
        assertEquals("不在开放时间", Solution.reserve(ID, 18, true), "周末 18 点已闭馆");
    }

    @Test
    @DisplayName("一天的两头：0 点和 23 点")
    void extremeHours() {
        assertEquals("不在开放时间", Solution.reserve(ID, 0, false), "工作日 0 点不在开放时间");
        assertEquals("不在开放时间", Solution.reserve(ID, 23, false), "工作日 23 点不在开放时间");
        assertEquals("不在开放时间", Solution.reserve(ID, 20, true), "周末 20 点不在开放时间");
    }
}
