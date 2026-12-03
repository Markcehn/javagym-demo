import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static List<Integer> queue(Integer... numbers) {
        return new ArrayList<>(List.of(numbers));
    }

    @Test
    @DisplayName("changeOrder：换号并返回旧号码")
    void changeOrderReturnsOld() {
        List<Integer> orders = queue(12, 15, 18);
        assertEquals(15, Solution.changeOrder(orders, 1, 40),
                "[12, 15, 18] 把下标 1 换成 40，应该返回旧号码 15");
        assertEquals(List.of(12, 40, 18), orders, "换号后队伍应该是 [12, 40, 18]");

        List<Integer> other = queue(501, 77, 230, 9);
        assertEquals(9, Solution.changeOrder(other, 3, 610),
                "[501, 77, 230, 9] 把最后一个（下标 3）换成 610，应该返回 9");
        assertEquals(501, Solution.changeOrder(other, 0, 502),
                "接着把下标 0 换成 502，应该返回 501");
        assertEquals(List.of(502, 77, 230, 610), other, "两次换号后队伍应该是 [502, 77, 230, 610]");
    }

    @Test
    @DisplayName("callNext：取走最前面的号码")
    void callNextTakesFront() {
        List<Integer> orders = queue(12, 15, 18);
        assertEquals(12, Solution.callNext(orders), "[12, 15, 18] 叫号应该返回 12");
        assertEquals(List.of(15, 18), orders, "叫号后队伍应该剩 [15, 18]");

        List<Integer> one = queue(305);
        assertEquals(305, Solution.callNext(one), "[305] 叫号应该返回 305");
        assertTrue(one.isEmpty(), "唯一的号码被叫走后，队伍应该是 []");
    }

    @Test
    @DisplayName("callNext：没人排队时返回 -1")
    void callNextEmpty() {
        List<Integer> orders = queue();
        assertEquals(-1, Solution.callNext(orders), "空队伍叫号应该返回 -1，不能抛出异常");
        assertTrue(orders.isEmpty(), "空队伍叫号后仍然是 []");
    }

    @Test
    @DisplayName("cancelOrder：按号码删，不是按下标删")
    void cancelByNumber() {
        List<Integer> orders = queue(3, 1, 2);
        assertTrue(Solution.cancelOrder(orders, 1), "[3, 1, 2] 退掉号码 1 应该返回 true");
        assertEquals(List.of(3, 2), orders,
                "退掉号码 1 后应该剩 [3, 2]；如果剩 [3, 1]，说明删成了下标 1");

        List<Integer> big = queue(250, 418, 77);
        assertTrue(Solution.cancelOrder(big, 418), "[250, 418, 77] 退掉号码 418 应该返回 true");
        assertEquals(List.of(250, 77), big,
                "退掉号码 418 后应该剩 [250, 77]（418 比列表长度大，按下标删会越界）");

        List<Integer> front = queue(2, 5, 1);
        assertTrue(Solution.cancelOrder(front, 2), "[2, 5, 1] 退掉号码 2 应该返回 true");
        assertEquals(List.of(5, 1), front, "退掉号码 2 后应该剩 [5, 1]，而不是删掉下标 2 的 1");
    }

    @Test
    @DisplayName("cancelOrder：号码不存在时不删任何东西")
    void cancelMissing() {
        List<Integer> orders = queue(3, 1, 2);
        assertFalse(Solution.cancelOrder(orders, 7), "[3, 1, 2] 里没有号码 7，应该返回 false");
        assertEquals(List.of(3, 1, 2), orders, "号码不存在时队伍应该保持 [3, 1, 2]");

        List<Integer> small = queue(40, 50, 60);
        assertFalse(Solution.cancelOrder(small, 1),
                "[40, 50, 60] 里没有号码 1，应该返回 false");
        assertEquals(List.of(40, 50, 60), small,
                "号码 1 不存在，队伍应该保持 [40, 50, 60]；如果少了 50，说明删成了下标 1");

        List<Integer> empty = queue();
        assertFalse(Solution.cancelOrder(empty, 5), "空队伍退单应该返回 false");
        assertTrue(empty.isEmpty(), "空队伍退单后仍然是 []");
    }

    @Test
    @DisplayName("cancelOrder：重复号码只删第一个")
    void cancelDuplicate() {
        List<Integer> orders = queue(8, 21, 8, 30, 8);
        assertTrue(Solution.cancelOrder(orders, 8), "[8, 21, 8, 30, 8] 退掉号码 8 应该返回 true");
        assertEquals(List.of(21, 8, 30, 8), orders, "只删第一个 8，应该剩 [21, 8, 30, 8]");
        assertTrue(Solution.cancelOrder(orders, 8), "再退一次号码 8 应该返回 true");
        assertEquals(List.of(21, 30, 8), orders, "再删掉一个 8，应该剩 [21, 30, 8]");
    }
}
