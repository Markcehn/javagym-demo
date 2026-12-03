public class Solution {

    public static int countMatches(Integer[] ledger, Integer[] counted) {
        int matches = 0;
        for (int i = 0; i < ledger.length; i++) {
            if (ledger[i] == null || counted[i] == null) {
                continue;
            }
            // Compare values, not references: == fails outside the Integer cache.
            if (ledger[i].equals(counted[i])) {
                matches++;
            }
        }
        return matches;
    }

    public static void main(String[] args) {
        Integer[] ledger = {12, 5, null, 40};
        Integer[] counted = {12, 6, 3, 40};
        System.out.println(countMatches(ledger, counted));
    }
}
