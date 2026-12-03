import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("示例：三位同学按预约顺序借书")
    void exampleSequence() {
        HoldQueue q = new HoldQueue();
        q.enqueue("小周");
        q.enqueue("阿敏");
        q.enqueue("大卫");
        assertEquals("[小周, 阿敏, 大卫]", q.toString(), "依次预约后队列应该是 [小周, 阿敏, 大卫]");
        assertEquals("小周", q.dequeue(), "第一次 dequeue() 应该返回最早预约的小周");
        assertEquals("[阿敏, 大卫]", q.toString(), "小周取走后队列应该是 [阿敏, 大卫]");
        assertEquals("阿敏", q.dequeue(), "第二次 dequeue() 应该返回阿敏");
        assertEquals("大卫", q.dequeue(), "第三次 dequeue() 应该返回大卫");
        assertEquals("[]", q.toString(), "三人都取走后队列应该是 []");
    }

    @Test
    @DisplayName("新建的空队列：dequeue 和 peek 返回 null")
    void emptyQueue() {
        HoldQueue q = new HoldQueue();
        assertTrue(q.isEmpty(), "新建的队列 isEmpty() 应该返回 true");
        assertEquals(0, q.size(), "新建的队列 size() 应该返回 0");
        assertNull(q.dequeue(), "空队列 dequeue() 应该返回 null，不能抛异常");
        assertNull(q.peek(), "空队列 peek() 应该返回 null，不能抛异常");
        assertEquals("[]", q.toString(), "空队列 dequeue() 之后仍然是 []");
    }

    @Test
    @DisplayName("只有一个人：取走后变空，还能再排")
    void singleElement() {
        HoldQueue q = new HoldQueue();
        q.enqueue("林林");
        assertFalse(q.isEmpty(), "有一个人时 isEmpty() 应该返回 false");
        assertEquals(1, q.size(), "有一个人时 size() 应该返回 1");
        assertEquals("林林", q.dequeue(), "唯一的人林林应该被取走");
        assertTrue(q.isEmpty(), "林林取走后 isEmpty() 应该返回 true");
        assertNull(q.dequeue(), "队列空了再 dequeue() 应该返回 null");
        q.enqueue("果果");
        assertEquals("果果", q.peek(), "空了以后再预约，果果应该排在队头");
        assertEquals(1, q.size(), "再预约一个人后 size() 应该是 1");
    }

    @Test
    @DisplayName("peek 只看不取")
    void peekDoesNotRemove() {
        HoldQueue q = new HoldQueue();
        q.enqueue("小海");
        q.enqueue("阿青");
        assertEquals("小海", q.peek(), "peek() 应该返回队头小海");
        assertEquals("小海", q.peek(), "再 peek() 一次还是小海");
        assertEquals(2, q.size(), "peek() 之后人数应该还是 2");
        assertEquals("小海", q.dequeue(), "peek() 之后 dequeue() 仍然返回小海");
        assertEquals("阿青", q.peek(), "小海取走后 peek() 应该是阿青");
        assertEquals("[阿青]", q.toString(), "peek() 不能删除元素，队列应该是 [阿青]");
    }

    @Test
    @DisplayName("预约和取书交替进行（示例外的数据，含重复名字）")
    void interleaved() {
        HoldQueue q = new HoldQueue();
        q.enqueue("Mia");
        q.enqueue("Ben");
        assertEquals("Mia", q.dequeue(), "先预约的 Mia 先取书");
        q.enqueue("Mia");
        q.enqueue("Zoe");
        assertEquals("[Ben, Mia, Zoe]", q.toString(), "Mia 重新预约要排到队尾，队列应该是 [Ben, Mia, Zoe]");
        assertEquals("Ben", q.dequeue(), "接下来应该是 Ben");
        q.enqueue("Ola");
        assertEquals("Mia", q.dequeue(), "接下来应该是重新排队的 Mia");
        assertEquals("Zoe", q.dequeue(), "接下来应该是 Zoe");
        assertEquals("Ola", q.dequeue(), "最后是 Ola");
        assertNull(q.dequeue(), "全部取完后 dequeue() 应该返回 null");
    }

    @Test
    @DisplayName("50 人排队：size 和顺序都正确")
    void manyReaders() {
        HoldQueue q = new HoldQueue();
        for (int i = 1; i <= 50; i++) {
            q.enqueue("读者" + i);
            assertEquals(i, q.size(), "预约了 " + i + " 个人后 size() 应该是 " + i);
        }
        for (int i = 1; i <= 50; i++) {
            assertEquals("读者" + i, q.dequeue(), "第 " + i + " 次 dequeue() 应该返回 读者" + i);
            assertEquals(50 - i, q.size(), "取走 " + i + " 个人后 size() 应该是 " + (50 - i));
        }
        assertTrue(q.isEmpty(), "50 人全部取走后队列应该为空");
    }
}
