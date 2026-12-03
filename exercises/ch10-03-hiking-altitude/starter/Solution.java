public class Solution {

    public static int[] segmentChanges(int[] heights) {
        // 第 1 步：先处理少于两个打卡点的情况：这时返回一个长度为 0 的新数组
        // 第 2 步：用 new 创建结果数组，想一想：n 个打卡点有几段路？
        // 第 3 步：用下标循环走每一段路，用这一段终点和起点的海拔算出变化，存进结果数组的对应格子
        // 第 4 步：返回结果数组
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] heights = {120, 180, 150, 150};
        int[] changes = segmentChanges(heights);
        for (int c : changes) {
            System.out.print(c + " ");
        }
        System.out.println(); // 应该输出 60 -30 0
    }
}
