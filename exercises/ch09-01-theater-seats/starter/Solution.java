public class Solution {

    public static int totalSeats(int rows, int first, int extra) {
        // 第 1 步：准备一个变量记录座位总数，开始时是 0
        // 第 2 步：用 for 循环从第 1 排数到第 rows 排，注意条件用 < 还是 <=
        // 第 3 步：算出这一排有几个座位（比第 1 排多了几个 extra？），加到总数上
        // 第 4 步：循环结束后返回总数
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(totalSeats(4, 10, 2)); // 应该输出 52
    }
}
