public class Solution {

    public static void main(String[] args) {
        Parcel p = new Parcel("王芳", 1200);
        System.out.println(p.getLabel());
    }
}

class Parcel {

    private String receiver;
    private int weight;

    Parcel(String receiver, int weight) {
        this.receiver = receiver;
        this.weight = weight;
    }

    public String getReceiver() {
        return receiver;
    }

    public int getWeight() {
        return weight;
    }

    public String getLabel() {
        return receiver + ":" + weight + "g";
    }
}
