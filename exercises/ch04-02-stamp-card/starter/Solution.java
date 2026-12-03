public class Solution {

    public static void main(String[] args) {
        // 在这里试用你的类，点「运行」就能看到输出
        StampCard card = new StampCard("小雨", 3);
        card.buy(8);
        System.out.println(card.freeCups()); // 应该输出 1
        card.redeemAll();
        System.out.println(card.getStamps()); // 应该输出 1
    }
}

class StampCard {

    // 第 1 步：声明 private 属性：持卡人、现有章数、一共换过的杯数

    StampCard(String owner, int stamps) {
        // 第 2 步：用 this 把两个参数存进属性；换过的杯数一开始是 0
    }

    public String getOwner() {
        // 第 3 步：返回持卡人
        return "";
    }

    public int getStamps() {
        // 第 3 步：返回现有章数
        return 0;
    }

    public void buy(int cups) {
        // 第 4 步：每杯一个章，把买的杯数加到现有章数上
    }

    public int freeCups() {
        // 第 5 步：想一想：10 个章换 1 杯，哪种运算能算出"能换几个整杯"？
        return 0;
    }

    public void redeemAll() {
        // 第 6 步：先把能换的杯数加到"换过的杯数"上
        // 第 7 步：再让卡上只剩下凑不满 10 个的零头章（哪种运算能求零头？）
    }

    public int getRedeemed() {
        // 第 8 步：返回一共换过的杯数
        return 0;
    }
}
