public class Solution {

    public static int finalBalance(int start, int[] changes) {
        int balance = start;
        for (int change : changes) {
            balance += change;
        }
        return balance;
    }

    public static void main(String[] args) {
        int[] week = {20, -12, 5};
        System.out.println(finalBalance(15, week));
    }
}
