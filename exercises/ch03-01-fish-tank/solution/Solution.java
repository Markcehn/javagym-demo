public class Solution {

    public static int volumeCm3(int length, int width, int height) {
        return length * width * height;
    }

    public static int liters(int length, int width, int height) {
        // Integer division drops the part below one liter.
        return volumeCm3(length, width, height) / 1000;
    }
}
