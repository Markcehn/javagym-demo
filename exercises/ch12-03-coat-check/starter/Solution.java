public class Solution {

    public static int findHook(String[] hooks, String guest) {
        // 第 1 步：如果 guest 是 null，直接返回 -1
        // 第 2 步：用下标循环从 0 号挂钩开始逐个查看
        // 第 3 步：当前挂钩是 null 就跳过；否则用不区分大小写的方法比较名字的内容（不要用 ==）
        // 第 4 步：一找到就返回当前下标；循环走完都没找到，返回 -1
        return -100;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        String[] hooks = {"Mila", null, "Jonas", "Ida"};
        System.out.println(findHook(hooks, "Jonas")); // 应该输出 2
    }
}
