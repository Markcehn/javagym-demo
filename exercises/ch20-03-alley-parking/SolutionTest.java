import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("示例：停三辆再依次开走，后停的先走")
    void pushPopOrder() {
        AlleyParking p = new AlleyParking(2);
        assertTrue(p.isEmpty(), "新建的停车场应该是空的");
        p.push("浙A01");
        p.push("浙B02");
        p.push("浙C03");
        assertEquals(3, p.size(), "停了 3 辆车，size() 应该是 3");
        assertFalse(p.isEmpty(), "有车时 isEmpty() 应该返回 false");
        assertEquals("浙C03", p.pop(), "第一次 pop 应该开走最后停进来的 \"浙C03\"");
        assertEquals("浙B02", p.pop(), "第二次 pop 应该开走 \"浙B02\"");
        assertEquals("浙A01", p.pop(), "第三次 pop 应该开走最里面的 \"浙A01\"");
        assertTrue(p.isEmpty(), "车全部开走后 isEmpty() 应该返回 true");
        assertEquals(0, p.size(), "车全部开走后 size() 应该是 0");
    }

    @Test
    @DisplayName("只停一辆车")
    void singleCar() {
        AlleyParking p = new AlleyParking(5);
        assertEquals(5, p.capacity(), "new AlleyParking(5) 的 capacity() 应该是 5");
        assertEquals(0, p.size(), "新建时 size() 应该是 0");
        p.push("苏E77");
        assertEquals(1, p.size(), "停一辆车后 size() 应该是 1");
        assertEquals("[苏E77]", p.toString(), "只有一辆车时 toString() 应该是 \"[苏E77]\"");
        assertEquals("苏E77", p.pop(), "pop 应该返回 \"苏E77\"");
        assertTrue(p.isEmpty(), "开走后应该是空的");
    }

    @Test
    @DisplayName("空栈 pop 返回 null，之后还能继续停车")
    void popEmpty() {
        AlleyParking p = new AlleyParking(1);
        assertNull(p.pop(), "空栈上 pop() 应该返回 null，不能抛出异常");
        assertNull(p.pop(), "再 pop 一次仍然应该返回 null");
        assertEquals(0, p.size(), "空栈 pop 之后 size() 仍然是 0");
        assertEquals("[]", p.toString(), "空栈的 toString() 应该是 \"[]\"");
        p.push("皖H05");
        assertEquals(1, p.size(), "空栈 pop 之后再停一辆，size() 应该是 1");
        assertEquals("皖H05", p.pop(), "这时 pop 应该返回 \"皖H05\"");
        assertNull(p.pop(), "再次变空后 pop 应该返回 null");
    }

    @Test
    @DisplayName("正好放满不扩容，再放一辆才变成两倍")
    void growsWhenFull() {
        AlleyParking p = new AlleyParking(3);
        p.push("鲁A1");
        p.push("鲁A2");
        p.push("鲁A3");
        assertEquals(3, p.capacity(), "new AlleyParking(3) 放 3 辆车正好放满，capacity() 应该还是 3");
        p.push("鲁A4");
        assertEquals(6, p.capacity(), "放第 4 辆时应该扩容成 6");
        assertEquals(4, p.size(), "放了 4 辆车，size() 应该是 4");
        assertEquals("[鲁A1, 鲁A2, 鲁A3, 鲁A4]", p.toString(), "扩容后车牌和顺序都不能丢");
        assertEquals("鲁A4", p.pop(), "扩容后 pop 应该返回最后停进来的 \"鲁A4\"");
        assertEquals("鲁A3", p.pop(), "接着 pop 应该返回 \"鲁A3\"");
    }

    @Test
    @DisplayName("从容量 1 开始连续扩容多次（示例外的数据）")
    void growsManyTimes() {
        AlleyParking p = new AlleyParking(1);
        int[] expected = {1, 2, 4, 4, 8};
        for (int i = 0; i < 5; i++) {
            p.push("车" + i);
            assertEquals(expected[i], p.capacity(),
                    "new AlleyParking(1) 放 " + (i + 1) + " 辆车后 capacity() 应该是 " + expected[i]);
        }
        for (int i = 5; i < 1000; i++) {
            p.push("车" + i);
        }
        assertEquals(1000, p.size(), "放 1000 辆车后 size() 应该是 1000");
        assertEquals(1024, p.capacity(), "从 1 开始翻倍，放 1000 辆车后 capacity() 应该是 1024");
        for (int i = 999; i >= 0; i--) {
            assertEquals("车" + i, p.pop(), "按后进先出，这次 pop 应该返回 \"车" + i + "\"");
        }
        assertNull(p.pop(), "1000 辆车全部开走后 pop 应该返回 null");
    }

    @Test
    @DisplayName("toString 只列出还在的车，pop 不缩小容量")
    void toStringAfterPop() {
        AlleyParking p = new AlleyParking(2);
        p.push("浙A01");
        p.push("浙B02");
        p.push("浙C03");
        assertEquals("[浙A01, 浙B02, 浙C03]", p.toString(), "停了三辆车，toString() 应该是 \"[浙A01, 浙B02, 浙C03]\"");
        p.pop();
        assertEquals("[浙A01, 浙B02]", p.toString(), "开走浙C03 后，toString() 不应该再包含它");
        assertEquals(4, p.capacity(), "pop 不会缩小数组，capacity() 应该还是 4");
        p.push("闽D99");
        assertEquals("[浙A01, 浙B02, 闽D99]", p.toString(), "再停一辆闽D99，应该放在原来浙C03 的位置");
        p.pop();
        p.pop();
        p.pop();
        assertEquals("[]", p.toString(), "车全部开走后 toString() 应该是 \"[]\"");
    }
}
