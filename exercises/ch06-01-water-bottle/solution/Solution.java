public class Solution {

    public static void main(String[] args) {
        WaterBottle b = new WaterBottle(500);
        b.fill();
        b.drink(120);
        System.out.println(b.getAmount()); // 380
    }
}

class WaterBottle {
    private int capacity;
    private int amount;

    public WaterBottle(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAmount() {
        return amount;
    }

    public void fill() {
        amount = capacity;
    }

    public void drink(int ml) {
        amount = amount - ml;
        // Never go below an empty bottle
        if (amount < 0) {
            amount = 0;
        }
    }
}
