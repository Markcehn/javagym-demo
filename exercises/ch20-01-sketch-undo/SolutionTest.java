import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("示例：三笔依次撤销，后画的先撤")
    void popInReverseOrder() {
        UndoHistory h = new UndoHistory();
        h.push("红色圆圈");
        h.push("蓝色直线");
        h.push("黄色星星");
        assertEquals("黄色星星", h.pop(), "第一次 pop 应该返回最后画的 \"黄色星星\"");
        assertEquals("蓝色直线", h.pop(), "第二次 pop 应该返回 \"蓝色直线\"");
        assertEquals("红色圆圈", h.pop(), "第三次 pop 应该返回最早画的 \"红色圆圈\"");
        assertTrue(h.isEmpty(), "三笔都撤销后 isEmpty() 应该返回 true");
    }

    @Test
    @DisplayName("只画了一笔")
    void singleStroke() {
        UndoHistory h = new UndoHistory();
        h.push("绿色小草");
        assertFalse(h.isEmpty(), "push 一笔后 isEmpty() 应该返回 false");
        assertEquals(1, h.size(), "push 一笔后 size() 应该是 1");
        assertEquals("绿色小草", h.pop(), "只有一笔时 pop 应该返回 \"绿色小草\"");
        assertEquals(0, h.size(), "pop 之后 size() 应该是 0");
        assertNull(h.pop(), "再 pop 一次时栈已经空了，应该返回 null");
    }

    @Test
    @DisplayName("peek 只看栈顶，不拿走")
    void peekDoesNotRemove() {
        UndoHistory h = new UndoHistory();
        h.push("紫色云朵");
        h.push("橙色太阳");
        assertEquals("橙色太阳", h.peek(), "peek() 应该返回栈顶 \"橙色太阳\"");
        assertEquals("橙色太阳", h.peek(), "连续 peek 两次结果应该一样");
        assertEquals(2, h.size(), "peek 之后栈里仍然应该是 2 笔");
        assertEquals("橙色太阳", h.pop(), "peek 之后 pop 仍然应该拿到 \"橙色太阳\"");
        assertEquals("紫色云朵", h.peek(), "pop 之后 peek() 应该返回新的栈顶 \"紫色云朵\"");
    }

    @Test
    @DisplayName("size 和 isEmpty 随 push / pop 变化")
    void sizeAndIsEmpty() {
        UndoHistory h = new UndoHistory();
        assertTrue(h.isEmpty(), "新建的 UndoHistory 应该是空的");
        assertEquals(0, h.size(), "新建的 UndoHistory 的 size() 应该是 0");
        for (int i = 1; i <= 7; i++) {
            h.push("第" + i + "笔");
            assertEquals(i, h.size(), "push " + i + " 笔之后 size() 应该是 " + i);
        }
        assertFalse(h.isEmpty(), "有 7 笔时 isEmpty() 应该返回 false");
        h.pop();
        h.pop();
        assertEquals(5, h.size(), "7 笔 pop 两次之后 size() 应该是 5");
    }

    @Test
    @DisplayName("空栈：pop 和 peek 返回 null，之后还能继续用")
    void emptyReturnsNull() {
        UndoHistory h = new UndoHistory();
        assertNull(h.pop(), "空栈上 pop() 应该返回 null，不能抛出异常");
        assertNull(h.peek(), "空栈上 peek() 应该返回 null，不能抛出异常");
        assertEquals(0, h.size(), "空栈 pop 之后 size() 仍然是 0");
        h.push("白色雪花");
        assertEquals("白色雪花", h.peek(), "空栈 pop 之后再 push，peek() 应该返回 \"白色雪花\"");
        assertEquals(1, h.size(), "这时 size() 应该是 1");
    }

    @Test
    @DisplayName("push 和 pop 交替（示例外的顺序）")
    void mixedOperations() {
        UndoHistory h = new UndoHistory();
        h.push("A");
        h.push("B");
        assertEquals("B", h.pop(), "push A、B 后 pop 应该返回 \"B\"");
        h.push("C");
        h.push("D");
        assertEquals("D", h.pop(), "再 push C、D 后 pop 应该返回 \"D\"");
        assertEquals("C", h.pop(), "接着 pop 应该返回 \"C\"");
        h.push("E");
        assertEquals("E", h.pop(), "push E 后 pop 应该返回 \"E\"");
        assertEquals("A", h.pop(), "最后 pop 应该返回最早放进去的 \"A\"");
        assertNull(h.pop(), "全部拿完后 pop 应该返回 null");
    }
}
