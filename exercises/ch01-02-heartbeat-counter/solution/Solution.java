public class Solution {

    public static long lifetimeBeats(int beatsPerMinute, int years) {
        // The L suffix makes the whole multiplication run in long, so nothing overflows.
        long minutesPerYear = 60L * 24 * 365;
        return minutesPerYear * beatsPerMinute * years;
    }
}
