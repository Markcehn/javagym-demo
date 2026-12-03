import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SolutionTest {

    @Test
    @DisplayName("题目示例：1024 被扫了两次")
    void example() {
        assertEquals(1, Solution.rejectedScans(new int[]{1024, 2048, 1024, 4096}),
                "rejectedScans({1024, 2048, 1024, 4096}) 应该返回 1");
    }

    @Test
    @DisplayName("示例之外：多个票号重复，且不挨着出现")
    void scatteredRepeats() {
        int[] scans = {501, 832, 77, 832, 501, 9100, 832, 77, 640};
        assertEquals(4, Solution.rejectedScans(scans),
                "{501, 832, 77, 832, 501, 9100, 832, 77, 640} 中 832 重复 2 次、501 和 77 各重复 1 次，应该返回 4");
    }

    @Test
    @DisplayName("同一张票被扫了很多次")
    void allSame() {
        assertEquals(2, Solution.rejectedScans(new int[]{7, 7, 7}),
                "rejectedScans({7, 7, 7}) 应该返回 2");
        assertEquals(5, Solution.rejectedScans(new int[]{999999, 999999, 999999, 999999, 999999, 999999}),
                "999999 一共出现 6 次，应该拒绝 5 次");
    }

    @Test
    @DisplayName("所有票号都不同：没有拒绝")
    void allDistinct() {
        assertEquals(0, Solution.rejectedScans(new int[]{1, 2, 3, 999999, 45}),
                "rejectedScans({1, 2, 3, 999999, 45}) 票号都不同，应该返回 0");
        assertEquals(0, Solution.rejectedScans(new int[]{318}),
                "只扫了一张票 {318}，应该返回 0");
    }

    @Test
    @DisplayName("没有人进场：空数组返回 0")
    void emptyArray() {
        assertEquals(0, Solution.rejectedScans(new int[]{}),
                "rejectedScans({}) 应该返回 0");
    }

    @Test
    @DisplayName("大量扫描：1000 次扫描只有 10 种票号")
    void manyScans() {
        int[] scans = new int[1000];
        for (int i = 0; i < scans.length; i++) {
            scans[i] = 1000 + i % 10;
        }
        assertEquals(990, Solution.rejectedScans(scans),
                "1000 次扫描里只有 10 种不同的票号，应该拒绝 990 次");
    }
}
