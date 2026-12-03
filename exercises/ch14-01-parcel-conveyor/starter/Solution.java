import java.util.Arrays;

public class Solution {

    public static int conveyorPass(int[] parcels) {
        // 第 1 步：准备一个计数变量，记录交换了几次
        // 第 2 步：用一个循环让下标从 0 开始往右走，每次看当前位置和它右边的位置（想一想循环条件，别让右边的下标越界）
        // 第 3 步：左边比右边重时，借助一个临时变量 temp，分三步把两个元素互换，并让计数加一
        // 第 4 步：走完一趟后返回计数
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] parcels = {500, 1200, 300, 800};
        int swaps = conveyorPass(parcels);
        System.out.println(Arrays.toString(parcels)); // 应该输出 [500, 300, 800, 1200]
        System.out.println(swaps);                    // 应该输出 2
    }
}
