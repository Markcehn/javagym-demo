public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        AlleyParking p = new AlleyParking(2);
        p.push("浙A01");
        p.push("浙B02");
        p.push("浙C03");
        System.out.println(p.capacity()); // 应该输出 4
        System.out.println(p);            // 应该输出 [浙A01, 浙B02, 浙C03]
        System.out.println(p.pop());      // 应该输出 浙C03
        System.out.println(p);            // 应该输出 [浙A01, 浙B02]
    }
}

class AlleyParking {
    private String[] cars;
    private int top;

    AlleyParking(int initialCapacity) {
        // 第 1 步：新建一个长度为 initialCapacity 的 String 数组，交给 cars
        // 第 2 步：把 top 设成表示「空栈」的那个值
    }

    public void push(String plate) {
        // 第 1 步：判断数组是不是已经放满了（下一个位置会不会超出数组长度）
        // 第 2 步：满了就新建一个两倍长的数组，用循环把旧车牌按原下标抄过去，再让 cars 指向新数组
        // 第 3 步：让 top 往上移一格，把 plate 放到新的栈顶位置
    }

    public String pop() {
        // 第 1 步：空栈时返回 null
        // 第 2 步：否则返回栈顶的车牌，同时让 top 减 1（注意先取后减）
        return null;
    }

    public boolean isEmpty() {
        // 第 1 步：想想空栈时 top 是多少，据此判断
        return false;
    }

    public int size() {
        // 第 1 步：车的数量和 top 有什么关系？
        return 0;
    }

    public int capacity() {
        // 第 1 步：容量就是数组的长度
        return 0;
    }

    public String toString() {
        // 第 1 步：从 "[" 开始拼接
        // 第 2 步：只循环下标 0 到 top，除了第一个，每个车牌前面先拼 ", "
        // 第 3 步：最后拼上 "]" 并返回
        return "";
    }
}
