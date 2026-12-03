public class Solution {

    // True if x (in front) should come after y.
    static boolean shouldSwap(Pet x, Pet y) {
        if (x.urgency != y.urgency) {
            return x.urgency < y.urgency;
        }
        return x.name.compareTo(y.name) > 0;
    }

    public static void sortQueue(Pet[] queue, int count) {
        // Bubble sort restricted to the filled part of the array.
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (shouldSwap(queue[j], queue[j + 1])) {
                    Pet temp = queue[j];
                    queue[j] = queue[j + 1];
                    queue[j + 1] = temp;
                }
            }
        }
    }

    public static void main(String[] args) {
        Pet[] queue = {new Pet("Bobo", 2), new Pet("Mimi", 5), new Pet("Kiki", 3), null, null};
        sortQueue(queue, 3);
        for (int i = 0; i < 3; i++) {
            System.out.println(queue[i].name + " " + queue[i].urgency);
        }
    }
}

class Pet {
    String name;
    int urgency;

    Pet(String name, int urgency) {
        this.name = name;
        this.urgency = urgency;
    }
}
