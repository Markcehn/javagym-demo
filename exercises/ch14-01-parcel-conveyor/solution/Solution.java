import java.util.Arrays;

public class Solution {

    public static int conveyorPass(int[] parcels) {
        int swaps = 0;
        // Exactly one bubble pass from left to right.
        for (int j = 0; j < parcels.length - 1; j++) {
            if (parcels[j] > parcels[j + 1]) {
                int temp = parcels[j];
                parcels[j] = parcels[j + 1];
                parcels[j + 1] = temp;
                swaps++;
            }
        }
        return swaps;
    }

    public static void main(String[] args) {
        int[] parcels = {500, 1200, 300, 800};
        int swaps = conveyorPass(parcels);
        System.out.println(Arrays.toString(parcels));
        System.out.println(swaps);
    }
}
