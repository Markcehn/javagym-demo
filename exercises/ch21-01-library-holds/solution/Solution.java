import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static void main(String[] args) {
        HoldQueue q = new HoldQueue();
        q.enqueue("小周");
        q.enqueue("阿敏");
        System.out.println(q.peek());
        System.out.println(q.dequeue());
        System.out.println(q);
        System.out.println(q.size());
    }
}

class HoldQueue {
    private List<String> list = new ArrayList<>();

    void enqueue(String reader) {
        list.add(reader);   // rear = end of the list
    }

    String dequeue() {
        if (list.isEmpty()) {
            return null;
        }
        return list.remove(0);   // front = index 0
    }

    String peek() {
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    boolean isEmpty() {
        return list.isEmpty();
    }

    int size() {
        return list.size();
    }

    public String toString() {
        return list.toString();
    }
}
