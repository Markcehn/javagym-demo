public class Solution {

    public static void main(String[] args) {
        RepairRack rack = new RepairRack(3);
        rack.enqueue("A");
        rack.enqueue("B");
        rack.enqueue("C");
        System.out.println(rack.dequeue());
        rack.enqueue("D");
        System.out.println(rack);
        System.out.println(rack.firstIndex() + " " + rack.lastIndex());
        rack.enqueue("E");
        System.out.println(rack + " 容量 " + rack.capacity());
    }
}

class RepairRack {
    private String[] array;
    private int first = -1;
    private int last = -1;

    RepairRack(int capacity) {
        array = new String[capacity];
    }

    void enqueue(String tag) {
        if (first == -1) {
            first = 0;
            last = 0;
        } else {
            last = (last + 1) % array.length;
            if (last == first) {
                // Full: double and copy in queue order starting at first.
                String[] newArray = new String[array.length * 2];
                for (int i = 0; i < array.length; i++) {
                    newArray[i] = array[(first + i) % array.length];
                }
                first = 0;
                last = array.length;   // old length, read before swapping arrays
                array = newArray;
            }
        }
        array[last] = tag;
    }

    String dequeue() {
        if (first == -1) {
            return null;
        }
        String result = array[first];
        if (first == last) {
            first = -1;
            last = -1;
        } else {
            first = (first + 1) % array.length;
        }
        return result;
    }

    public String toString() {
        if (first == -1) {
            return "[]";
        }
        String s = "[" + array[first];
        int i = first;
        while (i != last) {
            i = (i + 1) % array.length;
            s = s + ", " + array[i];
        }
        return s + "]";
    }

    int firstIndex() {
        return first;
    }

    int lastIndex() {
        return last;
    }

    int capacity() {
        return array.length;
    }

    boolean isEmpty() {
        return first == -1;
    }
}
