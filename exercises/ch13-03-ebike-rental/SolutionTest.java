import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    // new String(...) creates a distinct object, so comparing stations with == would fail.
    private static EBike bike(String code, String station, int battery, boolean reserved) {
        return new EBike(code, new String(station), battery, reserved);
    }

    private static String s(String text) {
        return new String(text);
    }

    @Test
    @DisplayName("题目示例：东门推荐 E-14，南湖推荐 E-12")
    void example() {
        EBike e11 = bike("E-11", "东门", 90, true);
        EBike e12 = bike("E-12", "南湖", 95, false);
        EBike e13 = bike("E-13", "东门", 40, false);
        EBike e14 = bike("E-14", "东门", 75, false);
        EBike[] bikes = {e11, null, e12, e13, e14};
        assertSame(e14, Solution.pickBike(bikes, s("东门")),
                "东门没被预订的车里电量最高的是 E-14，应该返回它（站点比较要用 equals，不能用 ==）");
        assertSame(e12, Solution.pickBike(bikes, s("南湖")),
                "南湖只有 E-12，应该返回它");
    }

    @Test
    @DisplayName("其他车队（示例之外的数据）")
    void otherFleet() {
        EBike a = bike("K-1", "图书馆", 55, false);
        EBike b = bike("K-2", "北站", 100, false);
        EBike c = bike("K-3", "图书馆", 81, false);
        EBike d = bike("K-4", "图书馆", 63, false);
        EBike e = bike("K-5", "北站", 20, false);
        EBike[] bikes = {a, b, c, d, e};
        assertSame(c, Solution.pickBike(bikes, s("图书馆")),
                "图书馆电量最高的是 K-3（81），应该返回它");
        assertSame(b, Solution.pickBike(bikes, s("北站")),
                "北站电量最高的是 K-2（100），应该返回它");
    }

    @Test
    @DisplayName("别的站点或已预订的车电量再高也不选")
    void skipUnqualified() {
        EBike reservedTop = bike("R-1", "东门", 99, true);
        EBike otherStation = bike("R-2", "西苑", 98, false);
        EBike ok1 = bike("R-3", "东门", 30, false);
        EBike ok2 = bike("R-4", "东门", 45, false);
        EBike reservedHigh = bike("R-5", "东门", 97, true);
        EBike[] bikes = {reservedTop, otherStation, ok1, ok2, reservedHigh};
        assertSame(ok2, Solution.pickBike(bikes, s("东门")),
                "第一辆车已被预订，不能当起点；东门合格的车里电量最高的是 R-4（45），应该返回它");
        EBike[] prefix = {bike("P-1", "东门站", 88, false), ok1};
        assertSame(ok1, Solution.pickBike(prefix, s("东门")),
                "站点 \"东门站\" 和 \"东门\" 不同，应该返回 R-3");
    }

    @Test
    @DisplayName("null 空位、合格的车在第一个或最后一个位置")
    void nullSlotsAndEnds() {
        EBike first = bike("N-1", "南湖", 70, false);
        EBike[] bikesFirst = {first, null, bike("N-2", "南湖", 65, false), null};
        assertSame(first, Solution.pickBike(bikesFirst, s("南湖")),
                "电量最高的 N-1 在第一个位置，应该返回它，并且不能因 null 抛出异常");
        EBike last = bike("N-4", "南湖", 66, false);
        EBike[] bikesLast = {null, bike("N-3", "南湖", 12, false), null, last};
        assertSame(last, Solution.pickBike(bikesLast, s("南湖")),
                "电量最高的 N-4 在最后一个位置，应该返回它");
        EBike only = bike("N-5", "北站", 50, false);
        assertSame(only, Solution.pickBike(new EBike[]{only}, s("北站")),
                "只有一辆车且合格，应该返回它");
    }

    @Test
    @DisplayName("电量相同选最靠前的、电量为 0 也算合格")
    void tiesAndZero() {
        EBike t1 = bike("T-1", "西苑", 60, false);
        EBike t2 = bike("T-2", "西苑", 80, false);
        EBike t3 = bike("T-3", "西苑", 80, false);
        EBike t4 = bike("T-4", "西苑", 80, false);
        EBike[] bikes = {t1, t2, null, t3, t4};
        assertSame(t2, Solution.pickBike(bikes, s("西苑")),
                "T-2、T-3、T-4 电量都是 80，应该返回最靠前的 T-2（电量相同时不要换）");
        EBike empty = bike("Z-1", "西苑", 0, false);
        EBike[] zero = {null, bike("Z-0", "西苑", 100, true), empty};
        assertSame(empty, Solution.pickBike(zero, s("西苑")),
                "唯一合格的 Z-1 电量是 0，仍然应该返回它，而不是 null");
    }

    @Test
    @DisplayName("没有合格的车返回 null")
    void noneQualifies() {
        EBike[] bikes = {bike("X-1", "东门", 90, true), null, bike("X-2", "南湖", 50, false)};
        assertNull(Solution.pickBike(bikes, s("东门")),
                "东门唯一的车已被预订，应该返回 null");
        assertNull(Solution.pickBike(bikes, s("西苑")),
                "西苑没有车，应该返回 null");
        assertNull(Solution.pickBike(new EBike[]{null, null}, s("东门")),
                "全是 null 空位，应该返回 null，不能抛出异常");
        assertNull(Solution.pickBike(new EBike[0], s("东门")),
                "空数组应该返回 null");
    }
}
