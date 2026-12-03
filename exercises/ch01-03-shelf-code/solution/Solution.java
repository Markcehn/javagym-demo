public class Solution {

    public static String shelfCode(char zone, int shelf, char layer) {
        // Using the String "-" (not the char '-') makes every + a string concatenation.
        String separator = "-";
        return zone + separator + shelf + separator + layer;
    }
}
