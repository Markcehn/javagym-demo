public class Solution {

    public static int stopsBetween(String route, char from, char to) {
        // 第 1 步：用 indexOf 分别找出上车站和下车站在线路字符串里的下标
        // 第 2 步：只要有一站找不到（想想 indexOf 找不到时返回什么），就返回 -1；注意下标 0 是「找到了」
        // 第 3 步：如果下车站在上车站前面，电车坐不回去，返回 -1
        // 第 4 步：其余情况，用两个下标算出要坐几站并返回
        return -100;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(stopsBetween("PLOFRZ", 'L', 'R')); // 应该输出 3
    }
}
