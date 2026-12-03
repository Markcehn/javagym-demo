public class Solution {

    public static void main(String[] args) {
        AlleyParking p = new AlleyParking(2);
        p.push("浙A01");
        p.push("浙B02");
        p.push("浙C03");
        System.out.println(p.capacity());
        System.out.println(p);
        System.out.println(p.pop());
        System.out.println(p);
    }
}

class AlleyParking {
    private String[] cars;
    private int top;

    AlleyParking(int initialCapacity) {
        cars = new String[initialCapacity];
        top = -1;
    }

    public void push(String plate) {
        if (top + 1 == cars.length) {
            // Full: copy everything into an array twice as long.
            String[] bigger = new String[2 * cars.length];
            for (int i = 0; i <= top; i++) {
                bigger[i] = cars[i];
            }
            cars = bigger;
        }
        top++;
        cars[top] = plate;
    }

    public String pop() {
        if (top < 0) {
            return null;
        }
        return cars[top--];
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return cars.length;
    }

    public String toString() {
        String result = "[";
        for (int i = 0; i <= top; i++) {
            if (i > 0) {
                result = result + ", ";
            }
            result = result + cars[i];
        }
        return result + "]";
    }
}
