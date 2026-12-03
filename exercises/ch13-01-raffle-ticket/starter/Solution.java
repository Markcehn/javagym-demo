public class Solution {

    public static int findWinner(int[] tickets, int winning) {
        // 第 1 步：用下标循环，从第 0 张券开始逐张查看
        // 第 2 步：如果当前这张的号码等于中奖号码，立刻返回当前下标（这样返回的就是第一次出现的位置）
        // 第 3 步：循环全部走完都没找到，才返回 -1（这一句写在循环后面，不要写进 else）
        return -100;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] tickets = {305, 118, 742, 560};
        System.out.println(findWinner(tickets, 742)); // 应该输出 2
    }
}
