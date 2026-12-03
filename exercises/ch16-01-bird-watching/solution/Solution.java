public class Solution {

    public static int averageBirds(Integer[] counts) {
        int total = 0;
        int days = 0;
        for (Integer c : counts) {
            if (c != null) {
                total += c; // safe: c is not null here
                days++;
            }
        }
        if (days == 0) {
            return 0;
        }
        return total / days;
    }

    public static void main(String[] args) {
        Integer[] counts = {12, null, 30, 9, null};
        System.out.println(averageBirds(counts));
    }
}
