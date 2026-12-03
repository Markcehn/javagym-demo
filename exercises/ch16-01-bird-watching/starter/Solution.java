public class Solution {

    public static int averageBirds(Integer[] counts) {
        // 第 1 步：准备两个 int 变量，一个累加鸟的总数，一个数有记录的天数
        // 第 2 步：遍历数组，遇到 null 就跳过（不能拿 null 做加法）
        // 第 3 步：不是 null 的元素，加进总数，天数加一
        // 第 4 步：一天记录都没有时返回 0，否则用整数除法算出平均值并返回
        return -1;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        Integer[] counts = {12, null, 30, 9, null};
        System.out.println(averageBirds(counts)); // 应该输出 17
    }
}
