public class Solution {

    public static int totalEggs(int[][] nests) {
        // 第 1 步：准备一个变量记录鸡蛋总数，从 0 开始
        // 第 2 步：外层循环依次走过每一排（排数是二维数组本身的长度）
        // 第 3 步：内层循环走过这一排的每个鸡窝（用这一排自己的长度），把鸡蛋数加到总数上
        // 第 4 步：两层循环都结束后，返回总数
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[][] nests = {{2, 0, 3}, {1, 4, 1}};
        System.out.println(totalEggs(nests)); // 应该输出 11
    }
}
