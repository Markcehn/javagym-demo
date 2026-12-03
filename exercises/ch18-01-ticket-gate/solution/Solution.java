import java.util.*;

public class Solution {

    public static int rejectedScans(int[] scans) {
        Set<Integer> admitted = new HashSet<>();
        int rejected = 0;
        for (int ticket : scans) {
            // add returns false when the ticket was already admitted.
            if (!admitted.add(ticket)) {
                rejected++;
            }
        }
        return rejected;
    }

    public static void main(String[] args) {
        int[] scans = {1024, 2048, 1024, 4096};
        System.out.println(rejectedScans(scans));
    }
}
