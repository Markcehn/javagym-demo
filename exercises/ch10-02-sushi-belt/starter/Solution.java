public class Solution {

    public static void tick(int[] belt) {
        // 第 1 步：先处理特殊情况：数组为空时直接结束方法（想一想：只有一盘时还需要特殊处理吗？）
        // 第 2 步：把最前面那一盘（下标 0）的编号先存进一个临时变量，否则它马上会被覆盖
        // 第 3 步：用下标循环从前往后，把每一格改成它后面那一格的值；想清楚循环到哪里为止才不会越界
        // 第 4 步：循环结束后，把临时变量里的编号放进最后一格
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] belt = {11, 25, 37, 42};
        tick(belt);
        for (int plate : belt) {
            System.out.print(plate + " ");
        }
        System.out.println(); // 应该输出 25 37 42 11
    }
}
