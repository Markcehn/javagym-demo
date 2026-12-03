public class Solution {

    public static Node removeAll(Node head, String ad) {
        // Drop matching nodes at the front; the head itself moves.
        while (head != null && head.elem.equals(ad)) {
            head = head.next;
        }
        if (head == null) {
            return null;
        }
        // head is now a kept node; remove matches after cur.
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.elem.equals(ad)) {
                cur.next = cur.next.next;   // stay on cur: the new next may match too
            } else {
                cur = cur.next;
            }
        }
        return head;
    }

    public static void main(String[] args) {
        Node head = new Node("牙膏广告");
        head.next = new Node("校园民谣");
        head.next.next = new Node("牙膏广告");
        head.next.next.next = new Node("晚间故事");
        head = removeAll(head, "牙膏广告");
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
