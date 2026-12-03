public class Solution {

    public static int stopsBetween(String route, char from, char to) {
        int start = route.indexOf(from);
        int end = route.indexOf(to);
        if (start < 0 || end < 0) {
            return -1;
        }
        if (end < start) {
            return -1;
        }
        return end - start;
    }

    public static void main(String[] args) {
        System.out.println(stopsBetween("PLOFRZ", 'L', 'R'));
    }
}
