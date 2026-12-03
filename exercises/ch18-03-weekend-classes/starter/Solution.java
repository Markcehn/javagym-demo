import java.util.*;

public class Solution {

    public static Set<Integer> bothDays(int[] saturday, int[] sunday) {
        // 第 1 步：把 sunday 的学号都放进一个 Set<Integer>，方便查询；重复签到会自动被挡掉
        // 第 2 步：新建一个结果集合，用 for-each 走遍 saturday
        // 第 3 步：周日集合里也有的学号，放进结果集合；最后返回结果
        return null;
    }

    public static Set<Integer> onlySaturday(int[] saturday, int[] sunday) {
        // 第 1 步：和上一个方法一样，先把 sunday 的学号放进一个集合
        // 第 2 步：走遍 saturday，把周日集合里「没有」的学号放进结果集合，最后返回
        return null;
    }

    public static Set<Integer> exactlyOneDay(int[] saturday, int[] sunday) {
        // 第 1 步：想一想哪种 Set 打印时会按从小到大排列，用它来装结果
        // 第 2 步：「只来一天」= 只来了周六的 + 只来了周日的
        // 第 3 步：可以直接用上面写好的 onlySaturday，交换两个参数的位置就能得到「只来了周日的」
        // 第 4 步：把两部分都放进结果集合，然后返回
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        int[] saturday = {12, 7, 30, 7};
        int[] sunday = {30, 45, 12, 8};
        System.out.println(onlySaturday(saturday, sunday));  // 应该输出 [7]
        System.out.println(exactlyOneDay(saturday, sunday)); // 应该输出 [7, 8, 45]
    }
}
