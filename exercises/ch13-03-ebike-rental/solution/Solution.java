public class Solution {

    public static EBike pickBike(EBike[] bikes, String station) {
        EBike best = null;
        for (EBike b : bikes) {
            if (b != null && b.station.equals(station) && !b.reserved) {
                // Strictly greater keeps the first bike on ties.
                if (best == null || b.battery > best.battery) {
                    best = b;
                }
            }
        }
        return best;
    }

    public static void main(String[] args) {
        EBike[] bikes = {
            new EBike("E-11", "东门", 90, true),
            null,
            new EBike("E-12", "南湖", 95, false),
            new EBike("E-13", "东门", 40, false),
            new EBike("E-14", "东门", 75, false)
        };
        EBike best = pickBike(bikes, "东门");
        if (best != null) {
            System.out.println(best.code);
        } else {
            System.out.println("没有合适的车");
        }
    }
}

class EBike {
    String code;
    String station;
    int battery;
    boolean reserved;

    EBike(String code, String station, int battery, boolean reserved) {
        this.code = code;
        this.station = station;
        this.battery = battery;
        this.reserved = reserved;
    }
}
