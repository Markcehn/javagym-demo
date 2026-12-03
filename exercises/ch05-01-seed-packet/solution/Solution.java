public class Solution {

    public static SeedPacket copyOf(SeedPacket p) {
        // A real copy needs a second object, not just a second reference.
        return new SeedPacket(p.plant, p.seeds);
    }

    public static boolean isSamePacket(SeedPacket a, SeedPacket b) {
        // == on references compares identity; works for null as well.
        return a == b;
    }

    public static void main(String[] args) {
        SeedPacket p = new SeedPacket("向日葵", 40);
        SeedPacket q = p;
        System.out.println(isSamePacket(p, q));
        System.out.println(isSamePacket(p, copyOf(p)));
    }
}

class SeedPacket {
    String plant;
    int seeds;

    SeedPacket(String plant, int seeds) {
        this.plant = plant;
        this.seeds = seeds;
    }
}
