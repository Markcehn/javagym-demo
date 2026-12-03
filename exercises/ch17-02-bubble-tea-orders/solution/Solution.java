import java.util.*;

public class Solution {

    public static int changeOrder(List<Integer> orders, int position, int newNumber) {
        // set returns the element that was replaced.
        return orders.set(position, newNumber);
    }

    public static int callNext(List<Integer> orders) {
        if (orders.isEmpty()) {
            return -1;
        }
        // remove(int) removes by index and returns the removed element.
        return orders.remove(0);
    }

    public static boolean cancelOrder(List<Integer> orders, int number) {
        // Passing an Integer selects remove(Object): remove by value.
        return orders.remove(Integer.valueOf(number));
    }

    public static void main(String[] args) {
        List<Integer> orders = new ArrayList<>();
        orders.add(3);
        orders.add(1);
        orders.add(2);
        System.out.println(cancelOrder(orders, 1));
        System.out.println(orders);
    }
}
