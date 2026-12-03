import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("构造方法：保存房间名和目标温度，当前温度是 18")
    void constructorAndGetters() {
        Thermostat t = new Thermostat("书房", 21);
        assertEquals("书房", t.getRoom(), "getRoom() 应该返回 \"书房\"");
        assertEquals(21, t.getTarget(), "getTarget() 应该返回 21");
        assertEquals(18, t.getCurrent(), "新温控器的 getCurrent() 应该是 18");
    }

    @Test
    @DisplayName("setCurrent 修改当前温度")
    void setCurrentUpdates() {
        Thermostat t = new Thermostat("厨房", 20);
        t.setCurrent(25);
        assertEquals(25, t.getCurrent(), "setCurrent(25) 之后 getCurrent() 应该是 25");
        assertEquals(20, t.getTarget(), "setCurrent 不应该改变目标温度");
    }

    @Test
    @DisplayName("raiseTarget 普通调高")
    void raiseTargetNormal() {
        Thermostat t = new Thermostat("客厅", 22);
        t.raiseTarget(3);
        assertEquals(25, t.getTarget(), "22 调高 3 应该是 25");
        t.raiseTarget(0);
        assertEquals(25, t.getTarget(), "raiseTarget(0) 不应该改变目标温度");
    }

    @Test
    @DisplayName("raiseTarget 最高只到 28（含正好到 28）")
    void raiseTargetCapped() {
        Thermostat a = new Thermostat("客厅", 22);
        a.raiseTarget(10);
        assertEquals(28, a.getTarget(), "22 调高 10 超过上限，应该是 28");
        Thermostat b = new Thermostat("卧室", 26);
        b.raiseTarget(2);
        assertEquals(28, b.getTarget(), "26 调高 2 正好是 28");
        b.raiseTarget(1);
        assertEquals(28, b.getTarget(), "已经是 28 再调高，还是 28");
    }

    @Test
    @DisplayName("当前温度低于目标：需要加热")
    void needsHeatingBelow() {
        Thermostat t = new Thermostat("客厅", 22);
        assertTrue(t.needsHeating(), "当前 18、目标 22，needsHeating() 应该返回 true");
    }

    @Test
    @DisplayName("当前温度等于目标：不需要加热，低 1 度就需要")
    void needsHeatingEqual() {
        Thermostat t = new Thermostat("浴室", 24);
        t.setCurrent(24);
        assertFalse(t.needsHeating(), "当前 24、目标 24，needsHeating() 应该返回 false");
        t.setCurrent(23);
        assertTrue(t.needsHeating(), "当前 23、目标 24，needsHeating() 应该返回 true");
    }

    @Test
    @DisplayName("当前温度高于目标：不需要加热；调高目标后又需要")
    void needsHeatingAbove() {
        Thermostat t = new Thermostat("卧室", 21);
        t.setCurrent(25);
        assertFalse(t.needsHeating(), "当前 25、目标 21，needsHeating() 应该返回 false");
        t.raiseTarget(5);
        assertTrue(t.needsHeating(), "目标调到 26 后，当前 25 需要加热，应该返回 true");
    }

    @Test
    @DisplayName("题目示例：status 显示加热中")
    void statusHeating() {
        Thermostat t = new Thermostat("客厅", 22);
        assertEquals("客厅：18/22 加热中", t.status(), "status() 格式不对");
    }

    @Test
    @DisplayName("status 显示待机（示例之外的数据）")
    void statusIdle() {
        Thermostat t = new Thermostat("卧室", 21);
        t.setCurrent(23);
        assertEquals("卧室：23/21 待机", t.status(), "当前高于目标时 status() 应该以 \"待机\" 结尾");
        t.setCurrent(21);
        assertEquals("卧室：21/21 待机", t.status(), "当前等于目标时也是 \"待机\"");
    }

    @Test
    @DisplayName("负数温度也能正确显示")
    void statusNegative() {
        Thermostat t = new Thermostat("阳台", 16);
        t.setCurrent(-3);
        assertEquals("阳台：-3/16 加热中", t.status(), "当前 -3 度时 status() 格式不对");
    }
}
