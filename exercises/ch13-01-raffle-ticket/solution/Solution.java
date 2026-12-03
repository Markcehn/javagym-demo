public class Solution {

    public static int findWinner(int[] tickets, int winning) {
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i] == winning) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] tickets = {305, 118, 742, 560};
        System.out.println(findWinner(tickets, 742));
    }
}
