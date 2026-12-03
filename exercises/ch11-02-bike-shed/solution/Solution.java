import java.util.Arrays;

public class Solution {

    public static int[] platesInShed(Bike[] shed) {
        int parked = 0;
        for (Bike b : shed) {
            if (b != null) {
                parked++;
            }
        }
        int[] plates = new int[parked];
        int next = 0;
        for (Bike b : shed) {
            if (b != null) {
                plates[next] = b.plate;
                next++;
            }
        }
        return plates;
    }

    public static void main(String[] args) {
        Bike[] shed = {new Bike(305), null, new Bike(118), null};
        System.out.println(Arrays.toString(platesInShed(shed)));
    }
}

class Bike {
    int plate;

    Bike(int plate) {
        this.plate = plate;
    }
}
