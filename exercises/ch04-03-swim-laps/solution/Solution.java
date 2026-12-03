public class Solution {

    public static void main(String[] args) {
        Swimmer s = new Swimmer("陈静", 25);
        s.swim(20);
        s.swim(6);
        System.out.println(s.getDistance());
        System.out.println(Swimmer.lapsFor(1000, 50));
    }
}

class Swimmer {

    private String name;
    private int poolLength;
    private int laps;

    Swimmer(String name, int poolLength) {
        this.name = name;
        this.poolLength = poolLength;
        this.laps = 0;
    }

    public String getName() {
        return name;
    }

    public void swim(int laps) {
        this.laps += laps;
    }

    public int getLaps() {
        return laps;
    }

    public int getDistance() {
        return laps * poolLength;
    }

    public static int lapsFor(int meters, int poolLength) {
        // Integer division drops the unfinished lap.
        return meters / poolLength;
    }

    public static double metersToKm(int meters) {
        return meters / 1000.0;
    }

    public double getDistanceKm() {
        return metersToKm(getDistance());
    }
}
