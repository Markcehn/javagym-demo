import java.util.*;

public class Solution {

    public static int changeOrder(List<Integer> orders, int position, int newNumber) {
        // 第 1 步：用 List 的「替换」方法把 position 位置换成 newNumber
        // 第 2 步：这个方法本身就会把被换掉的旧元素交给你，直接返回它即可
        return 0;
    }

    public static int callNext(List<Integer> orders) {
        // 第 1 步：先判断列表是不是空的，空的就返回 -1
        // 第 2 步：按下标删掉最前面的元素；按下标删的 remove 会返回被删掉的元素
        return 0;
    }

    public static boolean cancelOrder(List<Integer> orders, int number) {
        // 第 1 步：number 是 int，直接传给 remove 会被当成「下标」
        // 第 2 步：先把 number 变成一个 Integer 对象，再交给 remove，这样才会按「号码」删
        // 第 3 步：按元素删的 remove 返回 boolean，正好表示有没有删到
        return false;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        List<Integer> orders = new ArrayList<>();
        orders.add(3);
        orders.add(1);
        orders.add(2);
        System.out.println(cancelOrder(orders, 1)); // 应该输出 true
        System.out.println(orders);                 // 应该输出 [3, 2]
    }
}
