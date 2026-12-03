import java.util.Arrays;

public class Solution {

    public static int[] afterRetake(int[] scores, int index, int newScore) {
        // 第 1 步：先造一份真正的副本（新数组），不要只复制引用（int[] copy = scores 只是别名）
        // 第 2 步：判断 index 是不是合法下标（不小于 0，并且小于数组长度）
        // 第 3 步：合法的话，只在副本上改这一格的成绩
        // 第 4 步：返回副本，原数组保持不动
        return scores;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] scores = {120, 95, 140};
        int[] fixed = afterRetake(scores, 1, 130);
        System.out.println(Arrays.toString(fixed));  // 应该输出 [120, 130, 140]
        System.out.println(Arrays.toString(scores)); // 应该输出 [120, 95, 140]
    }
}
