public class Solution {

    public static int[] segmentChanges(int[] heights) {
        if (heights.length < 2) {
            return new int[0];
        }
        int[] changes = new int[heights.length - 1];
        for (int i = 0; i < changes.length; i++) {
            changes[i] = heights[i + 1] - heights[i];
        }
        return changes;
    }

    public static void main(String[] args) {
        int[] heights = {120, 180, 150, 150};
        int[] changes = segmentChanges(heights);
        for (int c : changes) {
            System.out.print(c + " ");
        }
        System.out.println();
    }
}
