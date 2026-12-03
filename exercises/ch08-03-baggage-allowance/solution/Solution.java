public class Solution {

    public static int baggageAllowance(String fareClass, boolean member) {
        int base = switch (fareClass) {
            case "basic" -> 0;
            case "saver", "economy" -> 23;
            case "premium" -> 28;
            case "business", "first" -> 32;
            default -> -1;
        };
        if (base < 0) {
            return -1;
        }
        return member ? base + 10 : base;
    }

    public static void main(String[] args) {
        System.out.println(baggageAllowance("premium", true));
    }
}
