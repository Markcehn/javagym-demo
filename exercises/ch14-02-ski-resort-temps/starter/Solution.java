import java.util.Arrays;

public class Solution {

    public static void warmestFirst(int[] temps) {
        // 第 1 步：选一种排序方法（冒泡或插入），先写出外层循环，想清楚一共要做几轮
        // 第 2 步：写内层循环，比较相邻的两个元素（插入排序则是往回找位置），注意下标不要越界
        // 第 3 步：想一想「从大到小」时比较符号应该朝哪个方向——这是和讲解里的例子唯一不同的地方
        // 第 4 步：需要交换时借助临时变量 temp；方法是 void，排好就行，不用返回
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] temps = {-3, 2, -8, 0, 5};
        warmestFirst(temps);
        System.out.println(Arrays.toString(temps)); // 应该输出 [5, 2, 0, -3, -8]
    }
}
