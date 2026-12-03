import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static final int[] SAT = {12, 7, 30, 7};
    private static final int[] SUN = {30, 45, 12, 8};

    @Test
    @DisplayName("题目示例：两天都来的是 12 和 30")
    void bothDaysExample() {
        assertEquals(Set.of(12, 30), Solution.bothDays(SAT, SUN),
                "bothDays({12, 7, 30, 7}, {30, 45, 12, 8}) 应该包含且只包含 12 和 30");
    }

    @Test
    @DisplayName("题目示例：只来周六的是 7")
    void onlySaturdayExample() {
        assertEquals(Set.of(7), Solution.onlySaturday(SAT, SUN),
                "onlySaturday({12, 7, 30, 7}, {30, 45, 12, 8}) 应该只包含 7");
    }

    @Test
    @DisplayName("题目示例：只来一天的按从小到大打印 [7, 8, 45]")
    void exactlyOneDayExample() {
        Set<Integer> result = Solution.exactlyOneDay(SAT, SUN);
        assertNotNull(result, "exactlyOneDay 不能返回 null");
        assertEquals("[7, 8, 45]", result.toString(),
                "exactlyOneDay({12, 7, 30, 7}, {30, 45, 12, 8}) 打印出来应该是 [7, 8, 45]");
    }

    @Test
    @DisplayName("示例之外的签到记录：多人重复签到")
    void otherRecords() {
        int[] sat = {501, 3, 77, 501, 2048, 9999, 3};
        int[] sun = {77, 1, 9999, 640, 77, 1, 3};
        assertEquals(Set.of(3, 77, 9999), Solution.bothDays(sat, sun),
                "两天都来的应该是 3、77、9999");
        assertEquals(Set.of(501, 2048), Solution.onlySaturday(sat, sun),
                "只来周六的应该是 501、2048");
        assertEquals(Set.of(1, 640), Solution.onlySaturday(sun, sat),
                "参数交换后，只在第一个数组里的应该是 1、640");
        assertEquals("[1, 501, 640, 2048]", Solution.exactlyOneDay(sat, sun).toString(),
                "只来一天的按从小到大应该打印 [1, 501, 640, 2048]");
    }

    @Test
    @DisplayName("两天没有共同的孩子")
    void noOverlap() {
        int[] sat = {40, 10, 20};
        int[] sun = {35, 5, 15, 5};
        Set<Integer> both = Solution.bothDays(sat, sun);
        assertNotNull(both, "bothDays 不能返回 null");
        assertTrue(both.isEmpty(), "没有共同学号时 bothDays 应该返回空集合");
        assertEquals(Set.of(10, 20, 40), Solution.onlySaturday(sat, sun),
                "没有共同学号时，周六的孩子都是只来周六的");
        assertEquals("[5, 10, 15, 20, 35, 40]", Solution.exactlyOneDay(sat, sun).toString(),
                "没有共同学号时，所有孩子都只来一天，应该打印 [5, 10, 15, 20, 35, 40]");
    }

    @Test
    @DisplayName("两天的孩子完全相同（顺序和重复次数不同）")
    void sameChildren() {
        int[] sat = {8, 8, 2, 6};
        int[] sun = {6, 2, 8, 2, 6};
        assertEquals(Set.of(2, 6, 8), Solution.bothDays(sat, sun),
                "两天孩子相同时，bothDays 应该是 2、6、8");
        Set<Integer> onlySat = Solution.onlySaturday(sat, sun);
        assertNotNull(onlySat, "onlySaturday 不能返回 null");
        assertTrue(onlySat.isEmpty(), "两天孩子相同时，onlySaturday 应该返回空集合");
        assertEquals("[]", Solution.exactlyOneDay(sat, sun).toString(),
                "两天孩子相同时，exactlyOneDay 应该打印 []");
    }

    @Test
    @DisplayName("有一天或两天都没人签到（空数组）")
    void emptyArrays() {
        int[] none = {};
        int[] some = {9, 4, 9};
        Set<Integer> both = Solution.bothDays(some, none);
        assertNotNull(both, "bothDays 不能返回 null");
        assertTrue(both.isEmpty(), "周日没人签到时，bothDays 应该返回空集合");
        assertEquals(Set.of(4, 9), Solution.onlySaturday(some, none),
                "周日没人签到时，周六的孩子都是只来周六的");
        Set<Integer> onlySat = Solution.onlySaturday(none, some);
        assertNotNull(onlySat, "onlySaturday 不能返回 null");
        assertTrue(onlySat.isEmpty(), "周六没人签到时，onlySaturday 应该返回空集合");
        assertEquals("[4, 9]", Solution.exactlyOneDay(none, some).toString(),
                "周六没人签到时，exactlyOneDay 应该打印 [4, 9]");
        assertEquals("[]", Solution.exactlyOneDay(none, none).toString(),
                "两天都没人签到时，exactlyOneDay 应该打印 []");
    }
}
