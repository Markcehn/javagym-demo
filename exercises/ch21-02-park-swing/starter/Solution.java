import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static List<String> homeOrder(String[] kids, int[] pushes, int slice) {
        // 第 1 步：复制一份 pushes 当作「每人还剩几下」，不要直接改 pushes
        // 第 2 步：建一个 List<Integer> 当队列，把下标 0、1、2…… 依次排到队尾；再建一个 List<String> 放结果
        // 第 3 步：队列不空就一直循环：取出队头的下标，让他荡 slice 和剩余次数中较小的那个数
        // 第 4 步：还有剩余就把这个下标排回队尾，否则把他的名字加进结果
        // 第 5 步：循环结束后返回结果
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        String[] kids = {"小米", "豆豆", "阿福"};
        int[] pushes = {5, 2, 4};
        System.out.println(homeOrder(kids, pushes, 2)); // 应该输出 [豆豆, 阿福, 小米]
    }
}
