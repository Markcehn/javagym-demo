import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("构造方法保存持卡人和初始章数")
    void constructorStores() {
        StampCard card = new StampCard("小雨", 3);
        assertEquals("小雨", card.getOwner(), "getOwner() 应该返回 \"小雨\"（构造方法里用 this 了吗？）");
        assertEquals(3, card.getStamps(), "初始章数应该是 3（构造方法里用 this 了吗？）");
        assertEquals(0, card.getRedeemed(), "新卡换过的杯数应该是 0");
    }

    @Test
    @DisplayName("买奶茶盖章，buy(0) 不变")
    void buyAddsStamps() {
        StampCard card = new StampCard("阿杰", 0);
        card.buy(4);
        card.buy(0);
        card.buy(2);
        assertEquals(6, card.getStamps(), "买 4 杯、0 杯、2 杯后应该有 6 个章");
    }

    @Test
    @DisplayName("题目示例：3 个章再买 8 杯，能换 1 杯")
    void freeCupsExample() {
        StampCard card = new StampCard("小雨", 3);
        card.buy(8);
        assertEquals(1, card.freeCups(), "11 个章时 freeCups() 应该返回 1");
        assertEquals(11, card.getStamps(), "freeCups() 只是查询，章数应该仍是 11");
    }

    @Test
    @DisplayName("不满 10 个章时不能换")
    void notEnoughStamps() {
        StampCard card = new StampCard("林林", 9);
        assertEquals(0, card.freeCups(), "9 个章时 freeCups() 应该返回 0");
        card.redeemAll();
        assertEquals(9, card.getStamps(), "9 个章时 redeemAll() 后章数应该仍是 9");
        assertEquals(0, card.getRedeemed(), "9 个章时 redeemAll() 后换过的杯数应该仍是 0");
    }

    @Test
    @DisplayName("题目示例：换完只剩零头章")
    void redeemExample() {
        StampCard card = new StampCard("小雨", 3);
        card.buy(8);
        card.redeemAll();
        assertEquals(1, card.getStamps(), "11 个章换完后应该剩 1 个章");
        assertEquals(1, card.getRedeemed(), "11 个章换完后换过的杯数应该是 1");
    }

    @Test
    @DisplayName("一次换好几杯，正好是 10 的倍数，多次累计")
    void redeemSeveralTimes() {
        StampCard card = new StampCard("Mia", 37);
        card.redeemAll();
        assertEquals(7, card.getStamps(), "37 个章换完后应该剩 7 个章");
        assertEquals(3, card.getRedeemed(), "37 个章应该换 3 杯");
        card.buy(13);
        card.redeemAll();
        assertEquals(0, card.getStamps(), "再买 13 杯共 20 个章，换完应该剩 0 个章");
        assertEquals(5, card.getRedeemed(), "两次一共应该换了 5 杯");
    }

    @Test
    @DisplayName("几张卡各算各的")
    void separateCards() {
        StampCard a = new StampCard("甲", 5);
        StampCard b = new StampCard("乙", 24);
        a.buy(1);
        b.redeemAll();
        assertEquals("甲", a.getOwner(), "第一张卡的持卡人应该仍是 \"甲\"");
        assertEquals(6, a.getStamps(), "第一张卡应该有 6 个章（属性是不是写成了 static？）");
        assertEquals(0, a.getRedeemed(), "第一张卡没换过，换过的杯数应该是 0");
        assertEquals(4, b.getStamps(), "第二张卡换完应该剩 4 个章");
        assertEquals(2, b.getRedeemed(), "第二张卡应该换了 2 杯");
    }
}
