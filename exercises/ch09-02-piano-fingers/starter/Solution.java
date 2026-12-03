public class Solution {

    public static int fingerTravel(int melody) {
        // 第 1 步：用取余取出最后一位，作为「上一个键」，再用整除去掉这一位
        // 第 2 步：用 while 循环，只要数字还没拆完，就取出新的最后一位
        // 第 3 步：算出新的一位和「上一个键」的距离（要正数），加到总距离上
        // 第 4 步：更新「上一个键」，并去掉最后一位，否则循环停不下来
        // 第 5 步：循环结束后返回总距离
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(fingerTravel(135)); // 应该输出 4
    }
}
