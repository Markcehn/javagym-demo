import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("Driver：构造方法和 getter")
    void driverGetters() {
        Driver a = new Driver("王芳", true);
        assertEquals("王芳", a.getName(), "getName() 应该返回 \"王芳\"");
        assertTrue(a.hasLicense(), "new Driver(\"王芳\", true) 的 hasLicense() 应该是 true");
        Driver b = new Driver("赵磊", false);
        assertEquals("赵磊", b.getName(), "getName() 应该返回 \"赵磊\"");
        assertFalse(b.hasLicense(), "new Driver(\"赵磊\", false) 的 hasLicense() 应该是 false");
    }

    @Test
    @DisplayName("Bus：保存线路名，新车没有司机")
    void busNew() {
        Bus bus = new Bus("112");
        assertEquals("112", bus.getLine(), "getLine() 应该返回 \"112\"");
        assertNull(bus.getDriver(), "新车的 getDriver() 应该是 null");
    }

    @Test
    @DisplayName("assignDriver 记住的是同一个司机对象")
    void assignStoresReference() {
        Driver wang = new Driver("王芳", true);
        Bus bus = new Bus("37");
        bus.assignDriver(wang);
        assertSame(wang, bus.getDriver(), "getDriver() 应该返回传进去的那个 Driver 对象");
    }

    @Test
    @DisplayName("换司机，以及传 null 取消司机")
    void assignReplaceAndRemove() {
        Driver a = new Driver("王芳", true);
        Driver b = new Driver("孙悦", true);
        Bus bus = new Bus("8");
        bus.assignDriver(a);
        bus.assignDriver(b);
        assertSame(b, bus.getDriver(), "换人之后 getDriver() 应该是新司机");
        bus.assignDriver(null);
        assertNull(bus.getDriver(), "assignDriver(null) 之后 getDriver() 应该是 null");
    }

    @Test
    @DisplayName("同一名司机可以排到两辆车上（多重性 *）")
    void sharedDriver() {
        Driver li = new Driver("李强", true);
        Bus morning = new Bus("5");
        Bus evening = new Bus("21");
        morning.assignDriver(li);
        evening.assignDriver(li);
        assertSame(li, morning.getDriver(), "5 路的司机应该是李强这个对象");
        assertSame(li, evening.getDriver(), "21 路的司机也应该是李强这个对象");
    }

    @Test
    @DisplayName("司机有驾照：可以出发")
    void canDepartLicensed() {
        Bus bus = new Bus("37");
        bus.assignDriver(new Driver("王芳", true));
        assertTrue(bus.canDepart(), "司机有驾照时 canDepart() 应该返回 true");
    }

    @Test
    @DisplayName("司机没有驾照：不能出发；换成有驾照的司机就可以")
    void canDepartUnlicensed() {
        Bus bus = new Bus("64");
        bus.assignDriver(new Driver("赵磊", false));
        assertFalse(bus.canDepart(), "司机没有驾照时 canDepart() 应该返回 false");
        bus.assignDriver(new Driver("孙悦", true));
        assertTrue(bus.canDepart(), "换成有驾照的司机后 canDepart() 应该返回 true");
    }

    @Test
    @DisplayName("没有司机：不能出发，也不能抛出空指针异常")
    void canDepartNoDriver() {
        Bus bus = new Bus("37");
        assertFalse(bus.canDepart(), "新车没有司机，canDepart() 应该返回 false");
        bus.assignDriver(new Driver("王芳", true));
        assertTrue(bus.canDepart(), "安排了有驾照的司机后 canDepart() 应该返回 true");
        bus.assignDriver(null);
        assertFalse(bus.canDepart(), "取消司机后 canDepart() 应该返回 false");
    }

    @Test
    @DisplayName("题目示例：describe 显示司机名")
    void describeWithDriver() {
        Bus bus = new Bus("37");
        bus.assignDriver(new Driver("王芳", true));
        assertEquals("37 路：王芳", bus.describe(), "describe() 格式不对");
    }

    @Test
    @DisplayName("没有司机时 describe 显示无司机（示例之外的数据）")
    void describeNoDriver() {
        Bus bus = new Bus("112");
        assertEquals("112 路：无司机", bus.describe(), "没有司机时 describe() 格式不对");
        bus.assignDriver(new Driver("周宁", false));
        assertEquals("112 路：周宁", bus.describe(), "安排司机后 describe() 应该显示司机名");
    }
}
