public class Solution {

    public static void main(String[] args) {
        Trip a = new Trip("东站", "机场", 35);
        Trip b = new Trip("东站", "机场", 35);
        Trip d = new Trip("图书馆", "体育馆", null);
        System.out.println(a);
        System.out.println(d);
        System.out.println(a.equals(b));
        System.out.println(a.equals(d));
    }
}

class Trip {
    String from;
    String to;
    Integer minutes;

    Trip(String from, String to, Integer minutes) {
        this.from = from;
        this.to = to;
        this.minutes = minutes;
    }

    public String toString() {
        if (minutes == null) {
            return from + " -> " + to + "，时长未知";
        }
        return from + " -> " + to + "，" + minutes + " 分钟";
    }

    public boolean equals(Object o) {
        if (!(o instanceof Trip)) {
            return false;
        }
        Trip other = (Trip) o;
        if (!from.equals(other.from) || !to.equals(other.to)) {
            return false;
        }
        if (minutes == null || other.minutes == null) {
            // Equal only when both are missing.
            return minutes == null && other.minutes == null;
        }
        return minutes.equals(other.minutes);
    }
}
