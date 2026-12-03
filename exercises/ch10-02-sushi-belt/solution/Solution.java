public class Solution {

    public static void tick(int[] belt) {
        if (belt.length == 0) {
            return;
        }
        int first = belt[0];
        for (int i = 0; i < belt.length - 1; i++) {
            belt[i] = belt[i + 1];
        }
        belt[belt.length - 1] = first;
    }

    public static void main(String[] args) {
        int[] belt = {11, 25, 37, 42};
        tick(belt);
        for (int plate : belt) {
            System.out.print(plate + " ");
        }
        System.out.println();
    }
}
