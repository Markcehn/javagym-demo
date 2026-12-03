import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    // new String(...) creates a distinct object, so comparing with == would fail.
    private static String s(String text) {
        return new String(text);
    }

    @Test
    @DisplayName("题目示例：Jonas 的大衣在 2 号挂钩")
    void example() {
        String[] hooks = {s("Mila"), null, s("Jonas"), s("Ida")};
        assertEquals(2, Solution.findHook(hooks, s("Jonas")),
                "findHook({\"Mila\", null, \"Jonas\", \"Ida\"}, \"Jonas\") 应该返回 2（比较内容要用 equals 一类的方法，不能用 ==）");
    }

    @Test
    @DisplayName("其他客人（示例之外的数据）")
    void otherGuests() {
        String[] hooks = {s("Theo"), s("Idalia"), null, s("Ida"), s("Ida"), s("Frieda")};
        assertEquals(3, Solution.findHook(hooks, s("Ida")),
                "名字要整个相同：\"Idalia\" 不是 \"Ida\"，应该返回 3（第一个 Ida）");
        assertEquals(1, Solution.findHook(hooks, s("Idalia")),
                "findHook(..., \"Idalia\") 应该返回 1");
        assertEquals(-1, Solution.findHook(hooks, s("Paul")),
                "Paul 没有寄存大衣，应该返回 -1");
        assertEquals(-1, Solution.findHook(hooks, s("Id")),
                "\"Id\" 只是名字的一部分，应该返回 -1");
    }

    @Test
    @DisplayName("名字大小写不同也算同一个人")
    void differentCase() {
        String[] hooks = {s("Mila"), null, s("JONAS"), s("Ida")};
        assertEquals(2, Solution.findHook(hooks, s("jonas")),
                "\"JONAS\" 和 \"jonas\" 是同一个人，应该返回 2");
        String[] other = {null, s("bEnTe"), s("Ole")};
        assertEquals(1, Solution.findHook(other, s("Bente")),
                "\"bEnTe\" 和 \"Bente\" 是同一个人，应该返回 1");
        assertEquals(2, Solution.findHook(other, s("OLE")),
                "\"Ole\" 和 \"OLE\" 是同一个人，应该返回 2");
    }

    @Test
    @DisplayName("第一个和最后一个挂钩")
    void firstAndLastHook() {
        String[] hooks = {s("Greta"), null, s("Malte"), null, s("Svea")};
        assertEquals(0, Solution.findHook(hooks, s("greta")),
                "Greta 在 0 号挂钩，应该返回 0");
        assertEquals(4, Solution.findHook(hooks, s("Svea")),
                "Svea 在最后一个挂钩，应该返回 4");
        String[] single = {s("Lio")};
        assertEquals(0, Solution.findHook(single, s("LIO")),
                "只有一个挂钩且名字匹配，应该返回 0");
    }

    @Test
    @DisplayName("空挂钩、空数组、null 和空字符串")
    void emptyHooksAndMissing() {
        String[] allEmpty = {null, null, null};
        assertEquals(-1, Solution.findHook(allEmpty, s("Mila")),
                "挂钩全是空的，应该返回 -1，不能抛出异常");
        assertEquals(-1, Solution.findHook(new String[0], s("Mila")),
                "没有挂钩（空数组），应该返回 -1");
        String[] hooks = {null, s("Mila"), null, s("Ida")};
        assertEquals(-1, Solution.findHook(hooks, null),
                "客人名字是 null，应该返回 -1，不能抛出异常");
        assertEquals(-1, Solution.findHook(hooks, s("")),
                "客人名字是空字符串，应该返回 -1");
        assertEquals(3, Solution.findHook(hooks, s("ida")),
                "跳过空挂钩后应该找到 Ida 在 3 号，返回 3");
    }
}
