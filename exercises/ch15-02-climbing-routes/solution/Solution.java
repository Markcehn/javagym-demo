public class Solution {

    public static int[] attemptsPerRoute(int[][] attempts) {
        if (attempts.length == 0) {
            return new int[0];
        }
        int routes = attempts[0].length;
        int[] totals = new int[routes];
        for (int c = 0; c < routes; c++) {
            for (int r = 0; r < attempts.length; r++) {
                totals[c] += attempts[r][c];
            }
        }
        return totals;
    }

    public static void main(String[] args) {
        int[][] attempts = {{3, 0, 2}, {1, 4, 0}};
        int[] totals = attemptsPerRoute(attempts);
        for (int i = 0; i < totals.length; i++) {
            System.out.print(totals[i] + " ");
        }
        System.out.println();
    }
}
