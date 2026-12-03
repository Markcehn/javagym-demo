import static org.junit.jupiter.api.Assertions.assertEquals;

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
        sb.append(cur == null ? "null" : "...");
        return sb.toString();
    }

    @Test
    @DisplayName("数线索卡：示例中的 4 张")
    void countExample() {
        Node head = build("图书馆", "食堂", "操场", "实验楼");
        assertEquals(4, Solution.countClues(head), "图书馆 -> 食堂 -> 操场 -> 实验楼 应该有 4 张卡");
        assertEquals("图书馆 -> 食堂 -> 操场 -> 实验楼 -> null", chain(head), "countClues 不应该修改链表");
    }

    @Test
    @DisplayName("数线索卡：空链表、只有一张、很多张")
    void countEdgeCases() {
        assertEquals(0, Solution.countClues(null), "head 是 null 时应该返回 0");
        assertEquals(1, Solution.countClues(build("校门")), "只有一张卡时应该返回 1");
        String[] many = new String[37];
        for (int i = 0; i < many.length; i++) {
            many[i] = "第" + i + "站";
        }
        assertEquals(37, Solution.countClues(build(many)), "37 个节点的链表应该返回 37");
    }

    @Test
    @DisplayName("找位置：第一张、中间、最后一张")
    void findExisting() {
        Node head = build("图书馆", "食堂", "操场", "实验楼");
        assertEquals(1, Solution.findPosition(head, "图书馆"), "图书馆是第 1 张卡");
        assertEquals(3, Solution.findPosition(head, "操场"), "操场是第 3 张卡");
        assertEquals(4, Solution.findPosition(head, new String("实验楼")),
                "实验楼是最后一张（第 4 张），要比较内容而不是用 ==");
        assertEquals("图书馆 -> 食堂 -> 操场 -> 实验楼 -> null", chain(head), "findPosition 不应该修改链表");
    }

    @Test
    @DisplayName("找位置：找不到、空链表、只有一张")
    void findMissing() {
        Node head = build("图书馆", "食堂", "操场", "实验楼");
        assertEquals(-1, Solution.findPosition(head, "宿舍"), "没有宿舍这张卡，应该返回 -1");
        assertEquals(-1, Solution.findPosition(null, "食堂"), "head 是 null 时应该返回 -1");
        assertEquals(1, Solution.findPosition(build("钟楼"), "钟楼"), "只有一张钟楼卡时应该返回 1");
        assertEquals(-1, Solution.findPosition(build("钟楼"), "湖边"), "只有一张钟楼卡，找湖边应该返回 -1");
    }

    @Test
    @DisplayName("找位置：同一地点出现多次，返回第一次")
    void findFirstOfDuplicates() {
        Node head = build("湖边", "画室", "湖边", "画室", "天台");
        assertEquals(2, Solution.findPosition(head, "画室"), "画室第一次出现在第 2 张卡");
        assertEquals(1, Solution.findPosition(head, "湖边"), "湖边第一次出现在第 1 张卡");
        assertEquals(5, Solution.findPosition(head, "天台"), "天台在第 5 张卡");
    }
}
