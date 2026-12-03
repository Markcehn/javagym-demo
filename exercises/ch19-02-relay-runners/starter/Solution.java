public class Solution {

    public static Node insertAfter(Node head, String target, String newcomer) {
        // 第 1 步：用 cur 从 head 出发往后走，找到第一个名字和 target 内容相同的节点
        // 第 2 步：找到后新建一个 newcomer 节点，先让新节点接上 cur 原来的下一个
        // 第 3 步：再让 cur 指向新节点（这两步顺序不能反），插完就可以停下
        // 第 4 步：不管找没找到，最后都返回 head
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Node head = new Node("小林");
        head.next = new Node("阿杰");
        head.next.next = new Node("小雨");
        head = insertAfter(head, "阿杰", "大鹏");
        for (Node p = head; p != null; p = p.next) {
            System.out.print(p.elem + " -> ");
        }
        System.out.println("null"); // 应该输出 小林 -> 阿杰 -> 大鹏 -> 小雨 -> null
    }
}

class Node {
    String elem;
    Node next;

    Node(String e) {
        elem = e;
    }
}
