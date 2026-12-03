public class Solution {

    public static int[] attemptsPerRoute(int[][] attempts) {
        // 第 1 步：如果一位会员都没有，直接返回一个长度为 0 的数组（这时表里没有第 0 行，拿不到列数）
        // 第 2 步：用第 0 行的长度得到线路数，新建一个这么长的 int 数组存放结果
        // 第 3 步：用两层循环走遍每一格，把这一格的次数加到它所在那一列对应的结果位置上
        // 第 4 步：返回结果数组
        return new int[0];
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[][] attempts = {{3, 0, 2}, {1, 4, 0}};
        int[] totals = attemptsPerRoute(attempts);
        for (int i = 0; i < totals.length; i++) {
            System.out.print(totals[i] + " ");
        }
        System.out.println(); // 应该输出 4 4 2
    }
}
