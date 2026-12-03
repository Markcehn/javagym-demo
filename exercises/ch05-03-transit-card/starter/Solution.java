public class Solution {

    public static int topUp(TransitCard card, int amount) {
        // 第 1 步：先检查 card 是不是 null，是的话按题目要求直接返回
        // 第 2 步：通过 card 修改它指向的那张卡的余额（调用者也会看到这个变化）
        // 第 3 步：返回充值后的余额
        return 0;
    }

    public static TransitCard replace(TransitCard old) {
        // 第 1 步：old 是 null 时，直接返回一张余额为 0 的新卡
        // 第 2 步：用 new 造一张新卡，余额取旧卡的余额
        // 第 3 步：把旧卡的余额改成 0
        // 第 4 步：把新卡 return 出去（给形参重新赋值是换不掉调用者的变量的）
        return null;
    }

    public static void main(String[] args) {
        // 在这里试用你的方法，点「运行」就能看到输出
        TransitCard c = new TransitCard(20);
        System.out.println(topUp(c, 50)); // 应该输出 70
        System.out.println(c.pay(3));     // 应该输出 true
        System.out.println(c.balance);    // 应该输出 67
    }
}

class TransitCard {
    int balance;

    TransitCard(int balance) {
        this.balance = balance;
    }

    boolean pay(int fare) {
        // 第 1 步：比较当前余额和车费，判断够不够
        // 第 2 步：够的话，从这张卡（this）的余额里扣掉车费，返回 true
        // 第 3 步：不够的话，余额不要动，返回 false
        return false;
    }
}
