public class Solution {

    public static int fareToTerminal(char station) {
        int fare = 0;
        // Deliberate fall-through: each case adds its own segment, then continues downstream.
        switch (station) {
            case 'A':
                fare += 3;
            case 'B':
                fare += 2;
            case 'C':
                fare += 4;
            case 'D':
                fare += 1;
            case 'E':
                break;
            default:
                return -1;
        }
        return fare;
    }

    public static void main(String[] args) {
        System.out.println(fareToTerminal('C'));
    }
}
