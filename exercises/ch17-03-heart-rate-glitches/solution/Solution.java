import java.util.*;

public class Solution {

    public static int removeGlitches(List<Integer> readings) {
        int removed = 0;
        // Walk backwards so that shifting elements never skips an unchecked one.
        for (int i = readings.size() - 1; i >= 0; i--) {
            int bpm = readings.get(i);
            if (bpm < 30 || bpm > 220) {
                readings.remove(i);
                removed++;
            }
        }
        return removed;
    }

    public static void main(String[] args) {
        List<Integer> readings = new ArrayList<>();
        readings.add(95);
        readings.add(0);
        readings.add(120);
        readings.add(250);
        readings.add(131);
        System.out.println(removeGlitches(readings));
        System.out.println(readings);
    }
}
