import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("copyOf 返回的是一个新袋子，不是原来那个")
    void copyIsNewObject() {
        SeedPacket p = new SeedPacket("向日葵", 40);
        SeedPacket copy = Solution.copyOf(p);
        assertNotNull(copy, "copyOf 不应该返回 null");
        assertNotSame(p, copy, "copyOf 必须用 new 造一个新袋子，不能直接返回 p");
    }

    @Test
    @DisplayName("新袋子的植物名和种子数与原来相同")
    void copyHasSameContent() {
        SeedPacket p = new SeedPacket("向日葵", 40);
        SeedPacket copy = Solution.copyOf(p);
        assertNotNull(copy, "copyOf 不应该返回 null");
        assertEquals("向日葵", copy.plant, "新袋子的植物名应该是 \"向日葵\"");
        assertEquals(40, copy.seeds, "新袋子的种子数应该是 40");

        SeedPacket basil = new SeedPacket("罗勒", 275);
        SeedPacket basilCopy = Solution.copyOf(basil);
        assertNotNull(basilCopy, "copyOf 不应该返回 null");
        assertEquals("罗勒", basilCopy.plant, "新袋子的植物名应该是 \"罗勒\"");
        assertEquals(275, basilCopy.seeds, "新袋子的种子数应该是 275");
    }

    @Test
    @DisplayName("种子数为 0 或 100000、植物名为空字符串")
    void copyEdgeValues() {
        SeedPacket empty = Solution.copyOf(new SeedPacket("", 0));
        assertNotNull(empty, "copyOf 不应该返回 null");
        assertEquals("", empty.plant, "植物名为 \"\" 时，新袋子的植物名也应该是 \"\"");
        assertEquals(0, empty.seeds, "种子数为 0 时，新袋子的种子数也应该是 0");

        SeedPacket big = Solution.copyOf(new SeedPacket("油菜", 100000));
        assertNotNull(big, "copyOf 不应该返回 null");
        assertEquals(100000, big.seeds, "种子数为 100000 时，新袋子的种子数也应该是 100000");
    }

    @Test
    @DisplayName("改新袋子不影响原袋，改原袋也不影响新袋子")
    void copyIsIndependent() {
        SeedPacket p = new SeedPacket("番茄", 60);
        SeedPacket copy = Solution.copyOf(p);
        assertNotNull(copy, "copyOf 不应该返回 null");
        copy.seeds = 15;
        assertEquals(60, p.seeds, "邻居拿走种子后，原袋的种子数应该还是 60");
        p.plant = "樱桃番茄";
        assertEquals("番茄", copy.plant, "改了原袋的植物名，新袋子的植物名应该还是 \"番茄\"");
    }

    @Test
    @DisplayName("别名指向同一个袋子：返回 true")
    void aliasIsSame() {
        SeedPacket p = new SeedPacket("向日葵", 40);
        SeedPacket q = p;
        assertTrue(Solution.isSamePacket(p, q), "q = p 之后，isSamePacket(p, q) 应该返回 true");
        assertTrue(Solution.isSamePacket(p, p), "isSamePacket(p, p) 应该返回 true");
    }

    @Test
    @DisplayName("内容相同的两个袋子：返回 false")
    void twinsAreDifferent() {
        SeedPacket a = new SeedPacket("薄荷", 33);
        SeedPacket b = new SeedPacket("薄荷", 33);
        assertFalse(Solution.isSamePacket(a, b), "两次 new 出来的袋子即使内容相同，也应该返回 false");
        SeedPacket p = new SeedPacket("向日葵", 40);
        assertFalse(Solution.isSamePacket(p, Solution.copyOf(p)), "isSamePacket(p, copyOf(p)) 应该返回 false");
    }

    @Test
    @DisplayName("参数为 null 的情况")
    void nullCases() {
        SeedPacket p = new SeedPacket("向日葵", 40);
        assertTrue(Solution.isSamePacket(null, null), "isSamePacket(null, null) 应该返回 true");
        assertFalse(Solution.isSamePacket(p, null), "isSamePacket(p, null) 应该返回 false");
        assertFalse(Solution.isSamePacket(null, p), "isSamePacket(null, p) 应该返回 false");
    }
}
