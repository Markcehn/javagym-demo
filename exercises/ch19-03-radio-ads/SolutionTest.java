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
    @DisplayName("删掉中间的一条广告")
    void removeMiddle() {
        Node head = build("早间新闻", "牙膏广告", "校园民谣");
        Node last = head.next.next;
        Node result = Solution.removeAll(head, "牙膏广告");
        assertEquals("早间新闻 -> 校园民谣 -> null", chain(result),
                "删掉牙膏广告后应该是 早间新闻 -> 校园民谣 -> null");
        assertSame(head, result, "第一档不是广告时，head 不变");
        assertSame(last, result.next, "校园民谣应该还是原来的节点");
    }

    @Test
    @DisplayName("广告在开头和结尾")
    void removeHeadAndTail() {
        Node head = build("牙膏广告", "校园民谣", "牙膏广告");
        Node song = head.next;
        Node result = Solution.removeAll(head, "牙膏广告");
        assertEquals("校园民谣 -> null", chain(result), "开头和结尾的牙膏广告都要删掉，只剩 校园民谣 -> null");
        assertSame(song, result, "新的 head 应该是原来的校园民谣节点");
    }

    @Test
    @DisplayName("连续好几条广告挨在一起（示例外的数据）")
    void removeConsecutive() {
        Node head = build("奶茶广告", "奶茶广告", "天气预报", "奶茶广告", "奶茶广告", "奶茶广告",
                "相声", "失物招领", "奶茶广告");
        Node result = Solution.removeAll(head, new String("奶茶广告"));
        assertEquals("天气预报 -> 相声 -> 失物招领 -> null", chain(result),
                "开头 2 条、中间连续 3 条、结尾 1 条奶茶广告都要删掉，节目名要比较内容");
    }

    @Test
    @DisplayName("全是广告：删完返回 null")
    void removeEverything() {
        assertNull(Solution.removeAll(build("牙膏广告", "牙膏广告"), "牙膏广告"),
                "两档都是牙膏广告，删完应该返回 null");
        assertNull(Solution.removeAll(build("牙膏广告"), "牙膏广告"),
                "只有一档且是牙膏广告，删完应该返回 null");
    }

    @Test
    @DisplayName("没有这条广告、只有一档、空链表")
    void nothingToRemove() {
        Node head = build("早间新闻", "校园民谣");
        Node result = Solution.removeAll(head, "奶茶广告");
        assertEquals("早间新闻 -> 校园民谣 -> null", chain(result), "没有奶茶广告时链表应该不变");
        assertSame(head, result, "没有要删的节点时应该返回原来的 head");
        Node single = build("相声");
        assertSame(single, Solution.removeAll(single, "牙膏广告"), "只有一档相声、删牙膏广告时，应该原样返回");
        assertEquals("相声 -> null", chain(single), "只有一档相声时链表不变");
        assertNull(Solution.removeAll(null, "牙膏广告"), "head 是 null 时应该返回 null");
    }
}
