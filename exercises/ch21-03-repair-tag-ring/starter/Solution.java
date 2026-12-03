public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        RepairRack rack = new RepairRack(3);
        rack.enqueue("A");
        rack.enqueue("B");
        rack.enqueue("C");
        System.out.println(rack.dequeue()); // 应该输出 A
        rack.enqueue("D");
        System.out.println(rack);           // 应该输出 [B, C, D]
        System.out.println(rack.firstIndex() + " " + rack.lastIndex()); // 应该输出 1 0
        rack.enqueue("E");
        System.out.println(rack + " 容量 " + rack.capacity()); // 应该输出 [B, C, D, E] 容量 6
    }
}

class RepairRack {
    private String[] array;
    private int first = -1;
    private int last = -1;

    RepairRack(int capacity) {
        array = new String[capacity];
    }

    void enqueue(String tag) {
        // 第 1 步：空队列（first 是 -1）时，first 和 last 都从下标 0 开始
        // 第 2 步：否则 last 往后走一格，别忘了取余，走到末尾要绕回 0
        // 第 3 步：如果 last 追上了 first，说明满了：建一个两倍长的新数组，从 first 开始按队列顺序复制旧元素
        // 第 4 步：复制完把 first、last 调整到新数组里的位置（last 是旧长度，注意在换数组之前取旧长度），再换上新数组
        // 第 5 步：最后把 tag 放进 last 指的那一格
    }

    String dequeue() {
        // 第 1 步：空队列返回 null
        // 第 2 步：先记下队头那一格的元素
        // 第 3 步：如果它是唯一的元素，first 和 last 都变回 -1；否则 first 往后走一格（同样要取余）
        // 第 4 步：返回刚才记下的元素
        return null;
    }

    public String toString() {
        // 第 1 步：空队列返回 "[]"
        // 第 2 步：从 first 出发，先拼上队头元素
        // 第 3 步：用一个下标一格一格往后走（要取余），每走一格拼上 ", " 和那一格的元素，走到 last 为止
        return "";
    }

    int firstIndex() {
        return first;
    }

    int lastIndex() {
        return last;
    }

    int capacity() {
        return array.length;
    }

    boolean isEmpty() {
        return first == -1;
    }
}
