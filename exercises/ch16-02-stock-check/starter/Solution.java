public class Solution {

    public static int countMatches(Integer[] ledger, Integer[] counted) {
        // 第 1 步：准备一个计数变量
        // 第 2 步：用下标循环同时看两个数组的同一格
        // 第 3 步：先确认两边都不是 null，有一边是 null 就跳过这一格
        // 第 4 步：两边都有数字时比较它们的值（想一想：两个 Integer 能不能用 == 比较？），相同就计数
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Integer[] ledger = {12, 5, null, 40};
        Integer[] counted = {12, 6, 3, 40};
        System.out.println(countMatches(ledger, counted)); // 应该输出 2
    }
}
