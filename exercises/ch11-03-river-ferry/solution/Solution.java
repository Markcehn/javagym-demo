public class Solution {

    public static void main(String[] args) {
        Ferry f = new Ferry(3, 500);
        System.out.println(f.board(new Passenger(60)));
        System.out.println(f.board(new Passenger(80)));
        System.out.println(f.board(new Passenger(70)));
        System.out.println(f.board(new Passenger(50)));
        System.out.println(f.totalWeight());
        System.out.println(f.heaviestWeight());
    }
}

class Passenger {
    int weight;

    Passenger(int weight) {
        this.weight = weight;
    }
}

class Ferry {
    Passenger[] seats;
    int count = 0;
    int maxLoad;

    Ferry(int capacity, int maxLoad) {
        seats = new Passenger[capacity];
        this.maxLoad = maxLoad;
    }

    boolean board(Passenger p) {
        if (p == null) {
            return false;
        }
        if (count >= seats.length) {
            return false;
        }
        if (totalWeight() + p.weight > maxLoad) {
            return false;
        }
        seats[count] = p;
        count++;
        return true;
    }

    int totalWeight() {
        int sum = 0;
        // Only the first count seats are occupied; the rest are null.
        for (int i = 0; i < count; i++) {
            sum += seats[i].weight;
        }
        return sum;
    }

    int heaviestWeight() {
        int max = 0;
        for (int i = 0; i < count; i++) {
            if (seats[i].weight > max) {
                max = seats[i].weight;
            }
        }
        return max;
    }
}
