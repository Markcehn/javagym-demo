import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    // Checks first, last, capacity and toString in one go.
    private static void state(RepairRack r, int first, int last, int cap, String text, String step) {
        assertEquals(first, r.firstIndex(), step + "之后 first 应该是 " + first);
        assertEquals(last, r.lastIndex(), step + "之后 last 应该是 " + last);
        assertEquals(cap, r.capacity(), step + "之后容量应该是 " + cap);
        assertEquals(text, r.toString(), step + "之后 toString() 应该是 " + text);
    }

    @Test
    @DisplayName("先挂先修：普通的入队出队")
    void fifoBasic() {
        RepairRack r = new RepairRack(4);
        r.enqueue("红车");
        r.enqueue("蓝车");
        r.enqueue("绿车");
        state(r, 0, 2, 4, "[红车, 蓝车, 绿车]", "挂上三张牌");
        assertEquals("红车", r.dequeue(), "第一次 dequeue() 应该返回最早的红车");
        assertEquals("蓝车", r.dequeue(), "第二次 dequeue() 应该返回蓝车");
        state(r, 2, 2, 4, "[绿车]", "摘下两张");
        assertEquals("绿车", r.dequeue(), "第三次 dequeue() 应该返回绿车");
        assertNull(r.dequeue(), "全部摘完后 dequeue() 应该返回 null");
    }

    @Test
    @DisplayName("空队列和只有一个元素：-1 与 first == last")
    void emptyAndSingle() {
        RepairRack r = new RepairRack(3);
        state(r, -1, -1, 3, "[]", "新建");
        assertNull(r.dequeue(), "空队列 dequeue() 应该返回 null");
        state(r, -1, -1, 3, "[]", "空队列 dequeue()");
        r.enqueue("X");
        state(r, 0, 0, 3, "[X]", "挂上 X");
        assertEquals("X", r.dequeue(), "唯一的元素 X 应该被摘下");
        state(r, -1, -1, 3, "[]", "摘下唯一的 X");
        assertTrue(r.isEmpty(), "摘下唯一的元素后队列应该为空");
        r.enqueue("Y");
        state(r, 0, 0, 3, "[Y]", "清空后再挂 Y（要从下标 0 重新开始）");
    }

    @Test
    @DisplayName("绕圈：last < first，first 也会绕回 0")
    void wrapAround() {
        RepairRack r = new RepairRack(3);
        r.enqueue("A");
        r.enqueue("B");
        r.enqueue("C");
        assertEquals("A", r.dequeue(), "dequeue() 应该返回 A");
        assertEquals("B", r.dequeue(), "dequeue() 应该返回 B");
        state(r, 2, 2, 3, "[C]", "摘下 A、B");
        r.enqueue("D");
        state(r, 2, 0, 3, "[C, D]", "挂上 D（last 绕回 0）");
        r.enqueue("E");
        state(r, 2, 1, 3, "[C, D, E]", "挂上 E（三格用满但还没追上 first，不扩容）");
        assertEquals("C", r.dequeue(), "dequeue() 应该返回 C");
        state(r, 0, 1, 3, "[D, E]", "摘下 C（first 绕回 0）");
        assertEquals("D", r.dequeue(), "dequeue() 应该返回 D");
        assertEquals("E", r.dequeue(), "dequeue() 应该返回 E");
        state(r, -1, -1, 3, "[]", "全部摘完");
    }

    @Test
    @DisplayName("没绕圈时满了：容量翻倍")
    void growNotWrapped() {
        RepairRack r = new RepairRack(2);
        r.enqueue("a");
        r.enqueue("b");
        state(r, 0, 1, 2, "[a, b]", "挂上 a、b");
        r.enqueue("c");
        state(r, 0, 2, 4, "[a, b, c]", "挂上 c（满了，扩容到 4）");
        r.enqueue("d");
        state(r, 0, 3, 4, "[a, b, c, d]", "挂上 d");
    }

    @Test
    @DisplayName("绕圈状态下满了：从 first 开始复制（示例外的数据）")
    void growWhileWrapped() {
        RepairRack r = new RepairRack(4);
        r.enqueue("P1");
        r.enqueue("P2");
        r.enqueue("P3");
        r.enqueue("P4");
        assertEquals("P1", r.dequeue(), "dequeue() 应该返回 P1");
        assertEquals("P2", r.dequeue(), "dequeue() 应该返回 P2");
        r.enqueue("P5");
        r.enqueue("P6");
        state(r, 2, 1, 4, "[P3, P4, P5, P6]", "摘两张再挂两张（绕圈，满了但还没扩容）");
        r.enqueue("P7");
        state(r, 0, 4, 8, "[P3, P4, P5, P6, P7]", "挂上 P7（last 追上 first，扩容到 8）");
        String[] expected = {"P3", "P4", "P5", "P6", "P7"};
        for (String e : expected) {
            assertEquals(e, r.dequeue(), "扩容后应该按队列顺序摘下 " + e);
        }
        assertNull(r.dequeue(), "全部摘完后 dequeue() 应该返回 null");
    }

    @Test
    @DisplayName("容量为 1：连续扩容")
    void capacityOne() {
        RepairRack r = new RepairRack(1);
        r.enqueue("甲");
        state(r, 0, 0, 1, "[甲]", "挂上甲");
        r.enqueue("乙");
        state(r, 0, 1, 2, "[甲, 乙]", "挂上乙（容量 1 满了，扩容到 2）");
        r.enqueue("丙");
        state(r, 0, 2, 4, "[甲, 乙, 丙]", "挂上丙（扩容到 4）");
        assertEquals("甲", r.dequeue(), "dequeue() 应该返回甲");
        state(r, 1, 2, 4, "[乙, 丙]", "摘下甲");
    }

    @Test
    @DisplayName("长时间混合操作，与 List 对照（示例外的数据）")
    void longMixedRun() {
        RepairRack r = new RepairRack(2);
        List<String> model = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            r.enqueue("牌" + i);
            model.add("牌" + i);
            if (i % 3 == 0) {
                for (int k = 0; k < 2; k++) {
                    String expected = model.remove(0);
                    assertEquals(expected, r.dequeue(), "第 " + i + " 轮应该摘下 " + expected);
                }
            }
            assertEquals(model.toString(), r.toString(), "第 " + i + " 轮之后队列内容应该是 " + model);
        }
        while (!model.isEmpty()) {
            String expected = model.remove(0);
            assertEquals(expected, r.dequeue(), "最后清空时应该依次摘下 " + expected);
        }
        assertNull(r.dequeue(), "全部摘完后 dequeue() 应该返回 null");
        assertEquals(-1, r.firstIndex(), "全部摘完后 first 应该是 -1");
    }
}
