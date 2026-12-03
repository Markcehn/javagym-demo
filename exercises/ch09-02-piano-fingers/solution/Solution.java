public class Solution {

    public static int fingerTravel(int melody) {
        // Walk the digits from right to left; distances are symmetric.
        int previous = melody % 10;
        melody = melody / 10;
        int total = 0;
        while (melody > 0) {
            int current = melody % 10;
            if (current > previous) {
                total += current - previous;
            } else {
                total += previous - current;
            }
            previous = current;
            melody = melody / 10;
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(fingerTravel(135)); // 4
    }
}
