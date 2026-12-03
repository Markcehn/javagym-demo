import java.util.Arrays;

public class Solution {

    public static void warmestFirst(int[] temps) {
        // Bubble sort, descending: smaller values bubble to the end.
        for (int i = 0; i < temps.length - 1; i++) {
            for (int j = 0; j < temps.length - 1 - i; j++) {
                if (temps[j] < temps[j + 1]) {
                    int temp = temps[j];
                    temps[j] = temps[j + 1];
                    temps[j + 1] = temp;
                }
            }
        }
    }

    public static void main(String[] args) {
        int[] temps = {-3, 2, -8, 0, 5};
        warmestFirst(temps);
        System.out.println(Arrays.toString(temps));
    }
}
