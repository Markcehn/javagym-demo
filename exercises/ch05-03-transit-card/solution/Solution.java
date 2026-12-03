public class Solution {

    public static int topUp(TransitCard card, int amount) {
        if (card == null) {
            return -1;
        }
        // The parameter is a copy of the caller's reference, so this changes the caller's card.
        card.balance += amount;
        return card.balance;
    }

    public static TransitCard replace(TransitCard old) {
        if (old == null) {
            return new TransitCard(0);
        }
        TransitCard fresh = new TransitCard(old.balance);
        old.balance = 0;
        // Reassigning the parameter would not affect the caller, so the new card is returned.
        return fresh;
    }

    public static void main(String[] args) {
        TransitCard c = new TransitCard(20);
        System.out.println(topUp(c, 50));
        System.out.println(c.pay(3));
        System.out.println(c.balance);
    }
}

class TransitCard {
    int balance;

    TransitCard(int balance) {
        this.balance = balance;
    }

    boolean pay(int fare) {
        if (balance >= fare) {
            balance -= fare;
            return true;
        }
        return false;
    }
}
