import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("余额足够：扣款并返回 true")
    void payEnough() {
        TransitCard c = new TransitCard(10);
        assertTrue(c.pay(3), "余额 10、车费 3 时 pay 应该返回 true");
        assertEquals(7, c.balance, "扣款后余额应该是 7");
        assertTrue(c.pay(0), "车费为 0 时 pay 应该返回 true");
        assertEquals(7, c.balance, "车费为 0 时余额应该仍是 7");
    }

    @Test
    @DisplayName("余额正好等于车费")
    void payExactBalance() {
        TransitCard c = new TransitCard(4);
        assertTrue(c.pay(4), "余额 4、车费 4 时 pay 应该返回 true");
        assertEquals(0, c.balance, "支付后余额应该是 0");
    }

    @Test
    @DisplayName("余额不足：不扣款并返回 false")
    void payNotEnough() {
        TransitCard c = new TransitCard(2);
        assertFalse(c.pay(3), "余额 2、车费 3 时 pay 应该返回 false");
        assertEquals(2, c.balance, "余额不足时余额应该仍是 2");
        TransitCard zero = new TransitCard(0);
        assertFalse(zero.pay(100), "余额 0、车费 100 时 pay 应该返回 false");
        assertEquals(0, zero.balance, "余额不足时余额应该仍是 0");
    }

    @Test
    @DisplayName("topUp 改的是调用者的那张卡")
    void topUpChangesCard() {
        TransitCard c = new TransitCard(20);
        assertEquals(70, Solution.topUp(c, 50), "topUp(余额 20 的卡, 50) 应该返回 70");
        assertEquals(70, c.balance, "充值后，调用者的卡余额也应该是 70");
        assertEquals(1070, Solution.topUp(c, 1000), "再充 1000 后应该返回 1070");
        assertEquals(1070, Solution.topUp(c, 0), "充 0 元时余额应该不变，返回 1070");
    }

    @Test
    @DisplayName("通过别名充值和扣款，原变量也能看到")
    void aliasSeesChange() {
        TransitCard c = new TransitCard(15);
        TransitCard alias = c;
        Solution.topUp(alias, 25);
        assertEquals(40, c.balance, "对别名充值 25 后，c.balance 应该是 40");
        alias.pay(6);
        assertEquals(34, c.balance, "通过别名扣款 6 后，c.balance 应该是 34");
    }

    @Test
    @DisplayName("补卡：返回新卡，余额转过去，旧卡清零")
    void replaceGivesNewCard() {
        TransitCard c = new TransitCard(35);
        TransitCard fresh = Solution.replace(c);
        assertNotNull(fresh, "replace 不应该返回 null");
        assertNotSame(c, fresh, "replace 必须返回一张新卡，不能返回旧卡本身");
        assertEquals(35, fresh.balance, "新卡余额应该是 35");
        assertEquals(0, c.balance, "补卡后旧卡余额应该是 0");

        TransitCard rich = new TransitCard(100000);
        TransitCard richFresh = Solution.replace(rich);
        assertNotNull(richFresh, "replace 不应该返回 null");
        assertEquals(100000, richFresh.balance, "新卡余额应该是 100000");
        assertEquals(0, rich.balance, "补卡后旧卡余额应该是 0");
    }

    @Test
    @DisplayName("topUp 遇到 null 返回 -1")
    void topUpNull() {
        assertEquals(-1, Solution.topUp(null, 50), "topUp(null, 50) 应该返回 -1，不能抛出异常");
    }

    @Test
    @DisplayName("replace 遇到 null 返回余额为 0 的新卡")
    void replaceNull() {
        TransitCard fresh = Solution.replace(null);
        assertNotNull(fresh, "replace(null) 应该返回一张新卡，而不是 null");
        assertEquals(0, fresh.balance, "replace(null) 返回的新卡余额应该是 0");
    }
}
