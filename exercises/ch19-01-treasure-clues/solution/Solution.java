public class Solution {

    public static int countClues(Node head) {
        int count = 0;
        Node cur = head;
        while (cur != null) {
            count++;
            cur = cur.next;
        }
        return count;
    }

    public static int findPosition(Node head, String place) {
        int position = 1;
        Node cur = head;
        while (cur != null) {
            if (cur.elem.equals(place)) {
                return position;
            }
            position++;
            cur = cur.next;
        }
        return -1;
    }

    public static void main(String[] args) {
        Node head = new Node("图书馆");
        head.next = new Node("食堂");
        head.next.next = new Node("操场");
        head.next.next.next = new Node("实验楼");
        System.out.println(countClues(head));
        System.out.println(findPosition(head, "操场"));
        System.out.println(findPosition(head, "宿舍"));
    }
}

class Node {
    String elem;
    Node next;

    Node(String e) {
        elem = e;
    }
}
