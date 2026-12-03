import java.util.Arrays;

public class Solution {

    public static int[] afterRetake(int[] scores, int index, int newScore) {
        // A real copy: a new array with the same contents.
        int[] result = scores.clone();
        if (index >= 0 && index < result.length) {
            result[index] = newScore;
        }
        return result;
    }

    public static void main(String[] args) {
        int[] scores = {120, 95, 140};
        int[] fixed = afterRetake(scores, 1, 130);
        System.out.println(Arrays.toString(fixed));
        System.out.println(Arrays.toString(scores));
    }
}
