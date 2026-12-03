public class Solution {

    public static int countClues(Node head) {
        // 第 1 步：准备一个计数器，再用一个变量 cur 从 head 出发（不要直接移动 head）
        // 第 2 步：只要 cur 还不是 null，就数一张，然后让 cur 走到下一个节点
        // 第 3 步：循环结束后返回计数器
        return 0;
    }

    public static int findPosition(Node head, String place) {
        // 第 1 步：和上面一样从 head 出发往后走，同时记住现在走到第几张（从 1 开始）
        // 第 2 步：每到一张卡，比较它的地点和 place 的内容，一样就立刻返回当前位置
        // 第 3 步：走到 null 还没找到，说明没有这个地点
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Node head = new Node("图书馆");
        head.next = new Node("食堂");
        head.next.next = new Node("操场");
        head.next.next.next = new Node("实验楼");
        System.out.println(countClues(head));           // 应该输出 4
        System.out.println(findPosition(head, "操场"));  // 应该输出 3
        System.out.println(findPosition(head, "宿舍"));  // 应该输出 -1
    }
}

class Node {
    String elem;
    Node next;

    Node(String e) {
        elem = e;
    }
}
