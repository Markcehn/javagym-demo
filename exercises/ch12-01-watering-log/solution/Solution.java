public class Solution {

    public static int countWateredDays(String log) {
        if (log == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < log.length(); i++) {
            char c = log.charAt(i);
            if (c == 'W' || c == 'w') {
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        System.out.println(countWateredDays("W..W.W"));
    }
}
