import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        HoldQueue q = new HoldQueue();
        q.enqueue("小周");
        q.enqueue("阿敏");
        System.out.println(q.peek());    // 应该输出 小周
        System.out.println(q.dequeue()); // 应该输出 小周
        System.out.println(q);           // 应该输出 [阿敏]
        System.out.println(q.size());    // 应该输出 1
    }
}

class HoldQueue {
    private List<String> list = new ArrayList<>();

    void enqueue(String reader) {
        // 第 1 步：新来的同学排到队尾，也就是 list 的末尾（用哪个 List 方法？）
    }

    String dequeue() {
        // 第 1 步：先判断队列是不是空的，空的就返回 null
        // 第 2 步：不空时，删掉下标 0 的元素并把它返回（删除方法本身就会返回被删的元素）
        return null;
    }

    String peek() {
        // 第 1 步：和 dequeue 一样，先处理空队列
        // 第 2 步：不空时，只读出下标 0 的元素，不要删除
        return null;
    }

    boolean isEmpty() {
        // 第 1 步：问 list 自己是不是空的
        return false;
    }

    int size() {
        // 第 1 步：队列里的人数就是 list 里的元素个数
        return 0;
    }

    public String toString() {
        return list.toString();
    }
}
