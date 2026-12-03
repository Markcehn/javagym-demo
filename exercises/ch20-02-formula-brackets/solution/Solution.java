import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static boolean isBalanced(String formula) {
        CharStack stack = new CharStack();
        for (int i = 0; i < formula.length(); i++) {
            char c = formula.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                Character open = stack.pop();
                if (open == null) {
                    return false;   // nothing left to match this closing bracket
                }
                if (c == ')' && open != '(') {
                    return false;
                }
                if (c == ']' && open != '[') {
                    return false;
                }
                if (c == '}' && open != '{') {
                    return false;
                }
            }
        }
        return stack.isEmpty();   // leftover opening brackets mean unbalanced
    }

    public static void main(String[] args) {
        System.out.println(isBalanced("3*(2+[4-1])"));
        System.out.println(isBalanced("([)]"));
    }
}

// A ready-made list-based stack. Do not change it.
class CharStack {
    private final List<Character> list = new ArrayList<>();

    public void push(Character c) {
        list.add(c);
    }

    public Character pop() {
        if (list.isEmpty()) {
            return null;
        }
        return list.remove(list.size() - 1);
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }
}
