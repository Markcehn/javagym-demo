import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static void main(String[] args) {
        UndoHistory h = new UndoHistory();
        h.push("红色圆圈");
        h.push("蓝色直线");
        h.push("黄色星星");
        System.out.println(h.peek());
        System.out.println(h.pop());
        System.out.println(h.pop());
        System.out.println(h.size());
    }
}

class UndoHistory {
    // The end of the list is the top of the stack.
    private final List<String> strokes = new ArrayList<>();

    public void push(String stroke) {
        strokes.add(stroke);
    }

    public String pop() {
        if (strokes.isEmpty()) {
            return null;
        }
        return strokes.remove(strokes.size() - 1);
    }

    public String peek() {
        if (strokes.isEmpty()) {
            return null;
        }
        return strokes.get(strokes.size() - 1);
    }

    public boolean isEmpty() {
        return strokes.isEmpty();
    }

    public int size() {
        return strokes.size();
    }
}
