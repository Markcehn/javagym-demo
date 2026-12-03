import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("星期一和星期四收厨余垃圾")
    void kitchenWaste() {
        assertEquals("厨余垃圾", Solution.binOfDay(1), "binOfDay(1) 应该返回 \"厨余垃圾\"");
        assertEquals("厨余垃圾", Solution.binOfDay(4), "binOfDay(4) 应该返回 \"厨余垃圾\"");
    }

    @Test
    @DisplayName("星期二和星期五收可回收物")
    void recyclable() {
        assertEquals("可回收物", Solution.binOfDay(2), "binOfDay(2) 应该返回 \"可回收物\"");
        assertEquals("可回收物", Solution.binOfDay(5), "binOfDay(5) 应该返回 \"可回收物\"");
    }

    @Test
    @DisplayName("星期三收有害垃圾")
    void hazardous() {
        assertEquals("有害垃圾", Solution.binOfDay(3), "binOfDay(3) 应该返回 \"有害垃圾\"");
    }

    @Test
    @DisplayName("周末不收垃圾")
    void weekend() {
        assertEquals("不收垃圾", Solution.binOfDay(6), "binOfDay(6) 应该返回 \"不收垃圾\"");
        assertEquals("不收垃圾", Solution.binOfDay(7), "binOfDay(7) 应该返回 \"不收垃圾\"");
    }

    @Test
    @DisplayName("0 和 8 不是合法的星期")
    void justOutside() {
        assertEquals("无效日期", Solution.binOfDay(0), "binOfDay(0) 应该返回 \"无效日期\"");
        assertEquals("无效日期", Solution.binOfDay(8), "binOfDay(8) 应该返回 \"无效日期\"");
    }

    @Test
    @DisplayName("负数和很大的数也是无效日期")
    void farOutside() {
        assertEquals("无效日期", Solution.binOfDay(-4), "binOfDay(-4) 应该返回 \"无效日期\"");
        assertEquals("无效日期", Solution.binOfDay(Integer.MAX_VALUE),
                "binOfDay(Integer.MAX_VALUE) 应该返回 \"无效日期\"");
        assertEquals("无效日期", Solution.binOfDay(Integer.MIN_VALUE),
                "binOfDay(Integer.MIN_VALUE) 应该返回 \"无效日期\"");
    }
}
