public class Solution {

    public static Node removeAll(Node head, String ad) {
        // 第 1 步：先处理开头：只要 head 不是 null 且 head 的节目是 ad，就让 head 往后挪一个
        // 第 2 步：开头处理完如果已经是 null，说明全删光了，直接返回
        // 第 3 步：用 cur 从（新的）head 出发，看 cur 的下一个节点：是 ad 就跳过它，不是就让 cur 往后走
        // 第 4 步：想一想跳过一个节点之后 cur 要不要立刻往后走（连续两个广告时会怎样？）
        // 第 5 步：返回新的 head
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Node head = new Node("牙膏广告");
        head.next = new Node("校园民谣");
        head.next.next = new Node("牙膏广告");
        head.next.next.next = new Node("晚间故事");
        head = removeAll(head, "牙膏广告");
        for (Node p = head; p != null; p = p.next) {
            System.out.print(p.elem + " -> ");
        }
        System.out.println("null"); // 应该输出 校园民谣 -> 晚间故事 -> null
    }
}

class Node {
    String elem;
    Node next;

    Node(String e) {
        elem = e;
    }
}
