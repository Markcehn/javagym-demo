public class Solution {

    public static int toSeconds(int minutes, int seconds) {
        return minutes * 60 + seconds;
    }

    public static String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int rest = totalSeconds % 60;
        // Tens and ones digits keep the seconds two characters wide without an if.
        return minutes + ":" + rest / 10 + rest % 10;
    }

    public static String pace(int minutes, int seconds, int km) {
        return formatTime(toSeconds(minutes, seconds) / km);
    }
}
