import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    // Builds a singly linked list from the given elements and returns its head.
    private static Node build(String... elems) {
        Node head = null;
        Node tail = null;
        for (String e : elems) {
            Node n = new Node(e);
            if (head == null) {
                head = n;
            } else {
                tail.next = n;
            }
            tail = n;
        }
        return head;
    }

    // Renders the chain as "A -> B -> null"; stops after 200 nodes to survive cycles.
    private static String chain(Node head) {
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        int steps = 0;
        while (cur != null && steps < 200) {
            sb.append(cur.elem).append(" -> ");
            cur = cur.next;
            steps++;
        }
        sb.append(cur == null ? "null" : "...（链表绕成了圈）");
        return sb.toString();
    }

    @Test
    @DisplayName("插在中间：示例 小林 -> 阿杰 -> 小雨")
    void insertMiddle() {
        Node head = build("小林", "阿杰", "小雨");
        Node second = head.next;
        Node third = head.next.next;
        Node result = Solution.insertAfter(head, "阿杰", "大鹏");
        assertEquals("小林 -> 阿杰 -> 大鹏 -> 小雨 -> null", chain(result),
                "在阿杰后面插入大鹏，链表应该变成 小林 -> 阿杰 -> 大鹏 -> 小雨 -> null");
        assertSame(head, result, "插在中间时应该返回原来的 head");
        assertSame(second, result.next, "阿杰应该还是原来的节点");
        assertSame(third, result.next.next.next, "小雨应该还是原来的节点，接在大鹏后面");
    }

    @Test
    @DisplayName("插在第一个节点后面（示例外的数据）")
    void insertAfterHead() {
        Node head = build("周周", "米粒", "阿宝", "豆豆");
        Node result = Solution.insertAfter(head, new String("周周"), "可乐");
        assertEquals("周周 -> 可乐 -> 米粒 -> 阿宝 -> 豆豆 -> null", chain(result),
                "在周周后面插入可乐，后面三个人都要保留，名字要比较内容");
        assertSame(head, result, "插在第一个节点后面时，head 不变");
    }

    @Test
    @DisplayName("插在最后一个节点后面")
    void insertAtTail() {
        Node head = build("小林", "阿杰", "小雨");
        Node result = Solution.insertAfter(head, "小雨", "大鹏");
        assertEquals("小林 -> 阿杰 -> 小雨 -> 大鹏 -> null", chain(result),
                "在最后一个（小雨）后面插入，大鹏成为最后一棒，它的 next 应该是 null");
    }

    @Test
    @DisplayName("只有一个节点的链表")
    void singleNode() {
        Node head = build("小林");
        Node result = Solution.insertAfter(head, "小林", "阿杰");
        assertEquals("小林 -> 阿杰 -> null", chain(result), "只有小林时在他后面插入阿杰，应该得到 小林 -> 阿杰 -> null");
        assertSame(head, result, "应该返回原来的 head");
    }

    @Test
    @DisplayName("名字重复：只插在第一次出现的后面")
    void firstMatchOnly() {
        Node head = build("阿宝", "米粒", "阿宝", "豆豆");
        Node result = Solution.insertAfter(head, "阿宝", "可乐");
        assertEquals("阿宝 -> 可乐 -> 米粒 -> 阿宝 -> 豆豆 -> null", chain(result),
                "阿宝出现了两次，只在第一个阿宝后面插入一个可乐");
    }

    @Test
    @DisplayName("找不到 target 或 head 是 null：链表不变")
    void notFoundOrEmpty() {
        Node head = build("小林", "阿杰");
        Node result = Solution.insertAfter(head, "老王", "大鹏");
        assertEquals("小林 -> 阿杰 -> null", chain(result), "找不到老王时链表应该保持不变");
        assertSame(head, result, "找不到时应该返回原来的 head");
        assertNull(Solution.insertAfter(null, "小林", "大鹏"), "head 是 null 时应该返回 null");
    }
}
