public class Solution {

    public static int warmestDay(int[] temps) {
        int best = 0;
        for (int i = 1; i < temps.length; i++) {
            // Strictly greater keeps the earliest day on ties.
            if (temps[i] > temps[best]) {
                best = i;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        int[] temps = {-12, 3, -5, 1};
        System.out.println(warmestDay(temps));
    }
}
