public class Solution {

    public static int fareToTerminal(char station) {
        // 第 1 步：准备一个 int 变量保存票价，初始为 0
        // 第 2 步：写 switch (station)，按线路顺序从 'A' 写到 'E'，每个站的 case 下面加上"从这站出发的那一段"的票价
        // 第 3 步：A 到 D 的 case 后面都不写 break，让程序贯穿下去，把后面各段的票价也加上
        // 第 4 步：到 'E' 时停下（break）；不是站名的字符交给 default，返回 -1
        // 第 5 步：最后返回票价
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        System.out.println(fareToTerminal('C')); // 应该输出 5
    }
}
