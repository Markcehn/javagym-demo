import java.util.*;

public class Solution {

    public static Set<Integer> bothDays(int[] saturday, int[] sunday) {
        Set<Integer> sundaySet = toSet(sunday);
        Set<Integer> result = new HashSet<>();
        for (int id : saturday) {
            if (sundaySet.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public static Set<Integer> onlySaturday(int[] saturday, int[] sunday) {
        Set<Integer> sundaySet = toSet(sunday);
        Set<Integer> result = new HashSet<>();
        for (int id : saturday) {
            if (!sundaySet.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public static Set<Integer> exactlyOneDay(int[] saturday, int[] sunday) {
        // TreeSet keeps the ids sorted, so toString prints them in ascending order.
        Set<Integer> result = new TreeSet<>();
        for (int id : onlySaturday(saturday, sunday)) {
            result.add(id);
        }
        for (int id : onlySaturday(sunday, saturday)) {
            result.add(id);
        }
        return result;
    }

    private static Set<Integer> toSet(int[] ids) {
        Set<Integer> set = new HashSet<>();
        for (int id : ids) {
            set.add(id);
        }
        return set;
    }

    public static void main(String[] args) {
        int[] saturday = {12, 7, 30, 7};
        int[] sunday = {30, 45, 12, 8};
        System.out.println(onlySaturday(saturday, sunday));
        System.out.println(exactlyOneDay(saturday, sunday));
    }
}
