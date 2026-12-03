public class Solution {

    public static int checkDigit(int code) {
        int thousands = code / 1000;
        int hundreds = code / 100 % 10;
        int tens = code / 10 % 10;
        int ones = code % 10;
        int weighted = thousands * 1 + hundreds * 2 + tens * 3 + ones * 4;
        return weighted % 10;
    }

    public static void main(String[] args) {
        System.out.println(checkDigit(2741));
    }
}
