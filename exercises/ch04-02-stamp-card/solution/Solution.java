public class Solution {

    public static void main(String[] args) {
        StampCard card = new StampCard("小雨", 3);
        card.buy(8);
        System.out.println(card.freeCups());
        card.redeemAll();
        System.out.println(card.getStamps());
    }
}

class StampCard {

    private String owner;
    private int stamps;
    private int redeemed;

    StampCard(String owner, int stamps) {
        this.owner = owner;
        this.stamps = stamps;
        this.redeemed = 0;
    }

    public String getOwner() {
        return owner;
    }

    public int getStamps() {
        return stamps;
    }

    public void buy(int cups) {
        stamps += cups;
    }

    public int freeCups() {
        return stamps / 10;
    }

    public void redeemAll() {
        // Count the free cups before the stamps are reduced.
        redeemed += freeCups();
        stamps = stamps % 10;
    }

    public int getRedeemed() {
        return redeemed;
    }
}
