public class Solution {

    public static void main(String[] args) {
        Thermostat t = new Thermostat("客厅", 22);
        System.out.println(t.status()); // 客厅：18/22 加热中
    }
}

class Thermostat {
    private String room;
    private int target;
    private int current;

    public Thermostat(String room, int target) {
        this.room = room;
        this.target = target;
        this.current = 18;
    }

    public String getRoom() {
        return room;
    }

    public int getTarget() {
        return target;
    }

    public int getCurrent() {
        return current;
    }

    public void setCurrent(int value) {
        current = value;
    }

    public void raiseTarget(int step) {
        target = target + step;
        // The device cannot be set above 28 degrees
        if (target > 28) {
            target = 28;
        }
    }

    public boolean needsHeating() {
        return current < target;
    }

    public String status() {
        String state = "待机";
        if (needsHeating()) {
            state = "加热中";
        }
        return room + "：" + current + "/" + target + " " + state;
    }
}
