import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static boolean isBalanced(String formula) {
        // 第 1 步：新建一个 CharStack，用 for 循环和 charAt 逐个取出公式里的字符
        // 第 2 步：遇到三种左括号之一，就把它压栈
        // 第 3 步：遇到右括号，就 pop 出栈顶；栈空（得到 null）或种类对不上，立刻返回 false
        // 第 4 步：其他字符直接跳过
        // 第 5 步：循环结束后，想一想栈里还剩东西意味着什么，据此返回结果
        return false;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(isBalanced("3*(2+[4-1])")); // 应该输出 true
        System.out.println(isBalanced("([)]"));        // 应该输出 false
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
