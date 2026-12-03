import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    private static List<Integer> readings(Integer... values) {
        return new ArrayList<>(List.of(values));
    }

    @Test
    @DisplayName("题目示例：两个异常读数")
    void example() {
        List<Integer> r = readings(95, 0, 120, 250, 131);
        assertEquals(2, Solution.removeGlitches(r), "[95, 0, 120, 250, 131] 应该删掉 2 个读数");
        assertEquals(List.of(95, 120, 131), r, "清理后应该剩 [95, 120, 131]");
    }

    @Test
    @DisplayName("示例之外的读数：重复的正常值和异常值")
    void otherReadings() {
        List<Integer> r = readings(300, 88, 88, 15, 172, 300, 64, 88);
        assertEquals(3, Solution.removeGlitches(r),
                "[300, 88, 88, 15, 172, 300, 64, 88] 应该删掉 3 个读数");
        assertEquals(List.of(88, 88, 172, 64, 88), r,
                "清理后应该剩 [88, 88, 172, 64, 88]，重复的正常读数都要留下，顺序不变");
    }

    @Test
    @DisplayName("相邻的异常读数一个也不能漏")
    void adjacentGlitches() {
        List<Integer> a = readings(0, 0, 140);
        assertEquals(2, Solution.removeGlitches(a), "[0, 0, 140] 应该删掉 2 个读数");
        assertEquals(List.of(140), a, "清理后应该剩 [140]；如果剩 [0, 140]，说明删完一个后跳过了下一个");

        List<Integer> b = readings(101, 5, 260, 0, 399, 110, 12, 12);
        assertEquals(6, Solution.removeGlitches(b),
                "[101, 5, 260, 0, 399, 110, 12, 12] 应该删掉 6 个读数");
        assertEquals(List.of(101, 110), b, "清理后应该剩 [101, 110]，连在一起的异常读数都要删掉");
    }

    @Test
    @DisplayName("范围端点：30 和 220 留下，29 和 221 删掉")
    void boundaries() {
        List<Integer> r = readings(29, 30, 220, 221);
        assertEquals(2, Solution.removeGlitches(r), "[29, 30, 220, 221] 应该删掉 2 个读数");
        assertEquals(List.of(30, 220), r, "30 和 220 是正常读数，清理后应该剩 [30, 220]");
    }

    @Test
    @DisplayName("全部是异常读数")
    void allGlitches() {
        List<Integer> r = readings(0, 0, 0, 400, 1);
        assertEquals(5, Solution.removeGlitches(r), "[0, 0, 0, 400, 1] 全部异常，应该删掉 5 个");
        assertTrue(r.isEmpty(), "全部删掉后列表应该是 []，实际是 " + r);
    }

    @Test
    @DisplayName("全部是正常读数")
    void noGlitches() {
        List<Integer> r = readings(72, 75, 75, 210);
        assertEquals(0, Solution.removeGlitches(r), "[72, 75, 75, 210] 全部正常，应该返回 0");
        assertEquals(List.of(72, 75, 75, 210), r, "全部正常时列表应该保持 [72, 75, 75, 210] 不变");
    }

    @Test
    @DisplayName("空列表")
    void emptyList() {
        List<Integer> r = readings();
        assertEquals(0, Solution.removeGlitches(r), "空列表应该返回 0，不能抛出异常");
        assertTrue(r.isEmpty(), "空列表处理后仍然是 []");
    }
}
