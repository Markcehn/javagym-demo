import java.util.ArrayList;
import java.util.List;

public class Solution {

    public static List<String> homeOrder(String[] kids, int[] pushes, int slice) {
        int[] left = new int[pushes.length];
        for (int i = 0; i < pushes.length; i++) {
            left[i] = pushes[i];
        }

        // Queue of kid indices: add = enqueue at rear, remove(0) = dequeue from front.
        List<Integer> queue = new ArrayList<>();
        for (int i = 0; i < kids.length; i++) {
            queue.add(i);
        }

        List<String> home = new ArrayList<>();
        while (!queue.isEmpty()) {
            int k = queue.remove(0);
            left[k] = left[k] - Math.min(slice, left[k]);
            if (left[k] > 0) {
                queue.add(k);
            } else {
                home.add(kids[k]);
            }
        }
        return home;
    }

    public static void main(String[] args) {
        String[] kids = {"小米", "豆豆", "阿福"};
        int[] pushes = {5, 2, 4};
        System.out.println(homeOrder(kids, pushes, 2));
    }
}
