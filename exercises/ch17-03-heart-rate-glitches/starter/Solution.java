import java.util.*;

public class Solution {

    public static int removeGlitches(List<Integer> readings) {
        // 第 1 步：准备一个计数变量，记录删掉了几个
        // 第 2 步：不要用 for-each 边遍历边删；改用下标循环，想一想从哪一头开始走才不会漏掉元素
        // 第 3 步：每个读数判断是否超出 30 到 220 的范围，超出就按「下标」把它删掉，并让计数加一
        // 第 4 步：循环结束后返回计数
        return 0;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        List<Integer> readings = new ArrayList<>();
        readings.add(95);
        readings.add(0);
        readings.add(120);
        readings.add(250);
        readings.add(131);
        System.out.println(removeGlitches(readings)); // 应该输出 2
        System.out.println(readings);                 // 应该输出 [95, 120, 131]
    }
}
