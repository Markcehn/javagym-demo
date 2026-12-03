import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        UndoHistory h = new UndoHistory();
        h.push("红色圆圈");
        h.push("蓝色直线");
        h.push("黄色星星");
        System.out.println(h.peek()); // 应该输出 黄色星星
        System.out.println(h.pop());  // 应该输出 黄色星星
        System.out.println(h.pop());  // 应该输出 蓝色直线
        System.out.println(h.size()); // 应该输出 1
    }
}

class UndoHistory {
    private final List<String> strokes = new ArrayList<>();

    public void push(String stroke) {
        // 第 1 步：把 stroke 加到 strokes 列表的末尾（末尾就是栈顶）
    }

    public String pop() {
        // 第 1 步：先判断列表是不是空的，空就返回 null
        // 第 2 步：不空时，删掉并返回列表的最后一个元素（想想最后一个的下标是多少）
        return null;
    }

    public String peek() {
        // 第 1 步：和 pop 一样，先处理空列表的情况
        // 第 2 步：返回最后一个元素，但这次不要删掉它
        return null;
    }

    public boolean isEmpty() {
        // 第 1 步：问一问 strokes 列表是不是空的
        return false;
    }

    public int size() {
        // 第 1 步：栈里有几笔，就是列表里有几个元素
        return -1;
    }
}
