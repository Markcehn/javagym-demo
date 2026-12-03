import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：中杯冰、小杯热、大杯冰")
    void examples() {
        assertEquals("中杯·冰", Solution.cupLabel(400, false), "cupLabel(400, false) 应该返回 \"中杯·冰\"");
        assertEquals("小杯·热", Solution.cupLabel(300, true), "cupLabel(300, true) 应该返回 \"小杯·热\"");
        assertEquals("大杯·冰", Solution.cupLabel(700, false), "cupLabel(700, false) 应该返回 \"大杯·冰\"");
    }

    @Test
    @DisplayName("示例之外：中杯热、小杯冰")
    void otherCombinations() {
        assertEquals("中杯·热", Solution.cupLabel(450, true), "cupLabel(450, true) 应该返回 \"中杯·热\"");
        assertEquals("小杯·冰", Solution.cupLabel(120, false), "cupLabel(120, false) 应该返回 \"小杯·冰\"");
    }

    @Test
    @DisplayName("小杯与中杯的分界：1、350、351")
    void boundarySmallMedium() {
        assertEquals("小杯·冰", Solution.cupLabel(1, false), "cupLabel(1, false) 应该返回 \"小杯·冰\"");
        assertEquals("小杯·热", Solution.cupLabel(350, true), "正好 350 毫升是小杯");
        assertEquals("中杯·热", Solution.cupLabel(351, true), "351 毫升是中杯");
    }

    @Test
    @DisplayName("中杯与大杯的分界：500、501、1000（冰饮）")
    void boundaryMediumLarge() {
        assertEquals("中杯·冰", Solution.cupLabel(500, false), "正好 500 毫升是中杯");
        assertEquals("大杯·冰", Solution.cupLabel(501, false), "501 毫升是大杯");
        assertEquals("大杯·冰", Solution.cupLabel(1000, false), "cupLabel(1000, false) 应该返回 \"大杯·冰\"");
    }

    @Test
    @DisplayName("热饮没有大杯：500 可以，501 和 1000 不行")
    void hotNoLarge() {
        assertEquals("中杯·热", Solution.cupLabel(500, true), "热饮正好 500 毫升是中杯，可以做");
        assertEquals("热饮没有大杯", Solution.cupLabel(501, true), "热饮 501 毫升应该返回 \"热饮没有大杯\"");
        assertEquals("热饮没有大杯", Solution.cupLabel(1000, true), "热饮 1000 毫升应该返回 \"热饮没有大杯\"");
    }

    @Test
    @DisplayName("容量为 0：不管冷热都是容量无效")
    void zeroVolume() {
        assertEquals("容量无效", Solution.cupLabel(0, true), "cupLabel(0, true) 应该返回 \"容量无效\"");
        assertEquals("容量无效", Solution.cupLabel(0, false), "cupLabel(0, false) 应该返回 \"容量无效\"");
    }
}
