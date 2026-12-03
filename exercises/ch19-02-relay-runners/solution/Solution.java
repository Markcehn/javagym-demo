public class Solution {

    public static Node insertAfter(Node head, String target, String newcomer) {
        Node cur = head;
        while (cur != null) {
            if (cur.elem.equals(target)) {
                Node n = new Node(newcomer);
                n.next = cur.next;   // grab the rest of the chain first
                cur.next = n;        // then hook the new node in
                return head;
            }
            cur = cur.next;
        }
        return head;
    }

    public static void main(String[] args) {
        Node head = new Node("小林");
        head.next = new Node("阿杰");
        head.next.next = new Node("小雨");
        head = insertAfter(head, "阿杰", "大鹏");
        for (Node p = head; p != null; p = p.next) {
            System.out.print(p.elem + " -> ");
        }
        System.out.println("null");
    }
}

class Node {
    String elem;
    Node next;

    Node(String e) {
        elem = e;
    }
}
